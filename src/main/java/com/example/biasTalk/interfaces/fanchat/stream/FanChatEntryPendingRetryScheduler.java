package com.example.biasTalk.interfaces.fanchat.stream;

import com.example.biasTalk.repository.fanchat.FanChatRedisKeys;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.PendingMessage;
import org.springframework.data.redis.connection.stream.PendingMessages;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 처리 실패로 pending 상태에 남은 신청 내역 재처리
 * <p>일정 시간 이상 처리되지 않은 메시지를 가져와(XCLAIM) 다시 저장을 시도한다.</p>
 * <p>전달 횟수가 MAX_DELIVERY_COUNT 이상이면 dead letter 스트림으로 옮기고 ACK 한다.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FanChatEntryPendingRetryScheduler {

	private static final int MAX_DELIVERY_COUNT = 3;
	private static final Duration MIN_IDLE_TIME = Duration.ofSeconds(60);
	private static final int BATCH_SIZE = 100;
	private static final String RETRY_CONSUMER = "retry-worker";

	private final StringRedisTemplate redisTemplate;
	private final FanChatEntryStreamProcessor processor;
	private final FanChatEntryDeadLetterPublisher deadLetterPublisher;

	@Scheduled(fixedDelay = 30_000, initialDelay = 30_000)
	public void retryPendingEntries() {
		String streamKey = FanChatRedisKeys.entryStreamKey();
		StreamOperations<String, String, String> ops = redisTemplate.opsForStream();

		PendingMessages pendingMessages = ops.pending(streamKey, FanChatEntryStreamProcessor.GROUP, Range.unbounded(), BATCH_SIZE);

		for (PendingMessage pending : pendingMessages) {
			if (pending.getElapsedTimeSinceLastDelivery().compareTo(MIN_IDLE_TIME) < 0) {
				continue; // 아직 처리 중일 수 있음
			}

			try {
				if (pending.getTotalDeliveryCount() >= MAX_DELIVERY_COUNT) {
					moveToDeadLetter(ops, streamKey, pending.getId());
				} else {
					retry(ops, streamKey, pending.getId());
				}
			} catch (Exception e) {
				log.error("streamId={} pending 메시지 재처리 중 오류", pending.getId(), e);
			}
		}
	}

	private void retry(StreamOperations<String, String, String> ops, String streamKey, RecordId id) {
		List<MapRecord<String, String, String>> claimed =
			ops.claim(streamKey, FanChatEntryStreamProcessor.GROUP, RETRY_CONSUMER, MIN_IDLE_TIME, id);

		// 다른 인스턴스가 먼저 가져간 경우 빈 목록
		for (MapRecord<String, String, String> record : claimed) {
			log.info("streamId={} 신청 내역 재처리", record.getId());
			processor.process(record.getId(), record.getValue());
		}
	}

	private void moveToDeadLetter(StreamOperations<String, String, String> ops, String streamKey, RecordId id) {
		List<MapRecord<String, String, String>> records = ops.range(streamKey, Range.closed(id.getValue(), id.getValue()));
		Map<String, String> fields = (records == null || records.isEmpty()) ? Map.of() : records.get(0).getValue();

		deadLetterPublisher.publish(id, fields, "재처리 " + MAX_DELIVERY_COUNT + "회 실패");

		log.error("streamId={} {}회 처리 실패로 dead letter 스트림으로 이동 fanChatId={}, entryOrder={}", id, MAX_DELIVERY_COUNT, fields.get("fanChatId"), fields.get("entryOrder"));
	}
}
