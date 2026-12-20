package com.example.biasTalk.interfaces.fanchat.stream;

import com.example.biasTalk.repository.fanchat.FanChatRedisKeys;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 더 이상 재처리하지 않을 신청 내역을 dead letter 스트림으로 옮기고 ACK 한다.
 * <p>재처리해도 성공할 수 없는 메시지(Processor)와 재처리 횟수를 초과한 메시지(재처리 스케줄러)가 함께 사용한다.</p>
 */
@Component
@RequiredArgsConstructor
public class FanChatEntryDeadLetterPublisher {

	private final StringRedisTemplate redisTemplate;

	/**
	 * @param id 원본 스트림 메시지 ID
	 * @param fields 원본 메시지 내용
	 * @param reason dead letter로 보낸 이유
	 */
	public void publish(RecordId id, Map<String, String> fields, String reason) {
		StreamOperations<String, String, String> ops = redisTemplate.opsForStream();

		Map<String, String> deadLetter = new HashMap<>(fields);
		deadLetter.put("originalId", id.getValue());
		deadLetter.put("reason", reason);

		ops.add(FanChatRedisKeys.entryDeadLetterStreamKey(), deadLetter);
		ops.acknowledge(FanChatRedisKeys.entryStreamKey(), FanChatEntryStreamProcessor.GROUP, id);
	}
}
