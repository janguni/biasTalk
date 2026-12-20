package com.example.biasTalk.global.config;

import com.example.biasTalk.interfaces.fanchat.stream.FanChatEntryStreamListener;
import com.example.biasTalk.interfaces.fanchat.stream.FanChatEntryStreamProcessor;
import com.example.biasTalk.repository.fanchat.FanChatRedisKeys;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamMessageListenerContainerOptions;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 신청 내역 스트림 소비 설정
 * <p>컨슈머 그룹을 만들고, 백그라운드에서 XREADGROUP으로 새 메시지를 가져와 리스너에 전달한다.</p>
 */
@Configuration
@EnableScheduling
@Slf4j
public class FanChatEntryStreamConfig {

	@Bean(initMethod = "start", destroyMethod = "stop")
	public StreamMessageListenerContainer<String, MapRecord<String, String, String>> fanChatEntryStreamContainer(
		RedisConnectionFactory connectionFactory,
		StringRedisTemplate redisTemplate,
		FanChatEntryStreamListener listener) {

		// 1. 컨슈머 그룹 생성
		String streamKey = FanChatRedisKeys.entryStreamKey();
		createGroupIfAbsent(redisTemplate, streamKey);

		// 2. 스트림 리스너 컨테이너 옵션 설정
		StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options =
			StreamMessageListenerContainerOptions.builder()
				.pollTimeout(Duration.ofSeconds(2)) // 2초 단위로 스트림에 메시지 있나 확인
				.batchSize(10)// 10개 꺼내서 처리
				.errorHandler(e -> log.error("신청 내역 스트림 읽기 오류", e))
				.build();

		// 3. 스트림 리스너 컨테이너 생성
		StreamMessageListenerContainer<String, MapRecord<String, String, String>> container =
			StreamMessageListenerContainer.create(connectionFactory, options);

		// 4. 구독 등록 (컨슈머 그룹 소속으로 마지막 전달 이후 메시지를 읽어 리스너에 전달)
		container.register(
			StreamMessageListenerContainer.StreamReadRequest
				.builder(StreamOffset.create(streamKey, ReadOffset.lastConsumed()))
				.consumer(Consumer.from(FanChatEntryStreamProcessor.GROUP, consumerName()))
				.autoAcknowledge(false) // DB 저장 성공 시에만 직접 ACK
				.cancelOnError(e -> false) // 오류가 나도 스트림 읽기 처리는 계속 진행
				.build(),
			listener
		);

		return container;
	}

	/**
	 * 컨슈머 그룹 생성 (스트림이 없으면 함께 생성, 이미 있으면 무시)
	 */
	private void createGroupIfAbsent(StringRedisTemplate redisTemplate, String streamKey) {
		try {
			redisTemplate.execute((RedisCallback<String>) connection ->
				connection.streamCommands().xGroupCreate(
					streamKey.getBytes(StandardCharsets.UTF_8),
					FanChatEntryStreamProcessor.GROUP,
					ReadOffset.from("0"), // 스트림의 첫번째 요소부터 읽음
					true // 스트림 없으면 스트림 생성
				)
			);
			log.debug("컨슈머 그룹 생성 (stream={}, group={})", streamKey, FanChatEntryStreamProcessor.GROUP);
		} catch (Exception e) {
			if (!isBusyGroup(e)) { // 컨슈머 그룹 있으면 무시
				throw e;
			}
		}
	}

	/**
	 * 컨슈머 그룹 중복 예외면 true
	 * @param e 예외
	 * @return 컨슈머 그룹 중복 예외 여부
	 */
	private boolean isBusyGroup(Throwable e) {
		for (Throwable t = e; t != null; t = t.getCause()) {
			if (t.getMessage() != null && t.getMessage().contains("BUSYGROUP")) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 서버 인스턴스별 컨슈머 이름
	 */
	private String consumerName() {
		try {
			return "worker-" + InetAddress.getLocalHost().getHostName();
		} catch (Exception e) {
			return "worker-" + UUID.randomUUID();
		}
	}
}
