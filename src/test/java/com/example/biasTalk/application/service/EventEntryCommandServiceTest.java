package com.example.biasTalk.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.biasTalk.application.service.commandDto.EventEntryCommand;
import com.example.biasTalk.application.service.commandService.EventEntryCommandService;
import com.example.biasTalk.domain.event.model.SeatReservationResult;
import com.example.biasTalk.domain.exception.DomainException;
import com.example.biasTalk.domain.exception.ErrorCode;
import com.example.biasTalk.repository.event.RedisEventSeatRepository;
import com.example.biasTalk.repository.event.SoldOutEventCache;
import java.time.LocalDateTime;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class EventEntryCommandServiceTest {

	private static final long EVENT_ID = 1L;
	private static final int FAN_COUNT = 50;
	private static final int REMAIN_COUNT = 10;

	@Container
	static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
		.withExposedPorts(6379);

	private RedisTemplate<String, String> redisTemplate;
	private RedisEventSeatRepository seatRepository;
	private EventEntryCommandService eventEntryService;
	private LettuceConnectionFactory connectionFactory;

	@BeforeEach
	void setUp() {
		connectionFactory = new LettuceConnectionFactory(
			new RedisStandaloneConfiguration(REDIS.getHost(), REDIS.getMappedPort(6379))
		);
		connectionFactory.afterPropertiesSet();

		redisTemplate = new RedisTemplate<>();
		redisTemplate.setConnectionFactory(connectionFactory);
		redisTemplate.setKeySerializer(new StringRedisSerializer());
		redisTemplate.setValueSerializer(new StringRedisSerializer());
		redisTemplate.setHashKeySerializer(new StringRedisSerializer());
		redisTemplate.setHashValueSerializer(new StringRedisSerializer());
		redisTemplate.afterPropertiesSet();

		redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();

		seatRepository = new RedisEventSeatRepository(redisTemplate, new SoldOutEventCache());
		eventEntryService = new EventEntryCommandService(seatRepository);

		// eventId=1 좌석을 remainCount만큼 오픈
		seatRepository.open(EVENT_ID, REMAIN_COUNT);
	}

	@AfterEach
	void tearDown() {
		if (connectionFactory != null) {
			connectionFactory.destroy();
		}
	}

	@DisplayName("50명이 동시에 신청해도 잔여석(10)만큼만 성공해야 한다")
	@Test
	void applyEventEntry_concurrent() throws InterruptedException {
		ExecutorService executor = Executors.newFixedThreadPool(FAN_COUNT);
		CyclicBarrier barrier = new CyclicBarrier(FAN_COUNT);
		CountDownLatch latch = new CountDownLatch(FAN_COUNT);

		AtomicInteger successCount = new AtomicInteger();
		AtomicInteger fullCount = new AtomicInteger();
		AtomicInteger otherFailCount = new AtomicInteger();

		for (int i = 0; i < FAN_COUNT; i++) {
			String email = "fan" + i + "@example.com";
			executor.execute(() -> {
				try {
					barrier.await();
				} catch (InterruptedException | BrokenBarrierException e) {
					Thread.currentThread().interrupt();
					latch.countDown();
					return;
				}

				EventEntryCommand command = new EventEntryCommand(EVENT_ID, email, "팬");
				try {
					eventEntryService.applyEventEntry(command);
					successCount.getAndIncrement();
				} catch (DomainException e) {
					if (e.getErrorCode() == ErrorCode.EVENT_ENTRY_FULL) {
						fullCount.getAndIncrement();
					} else {
						otherFailCount.getAndIncrement();
					}
				} catch (Exception e) {
					otherFailCount.getAndIncrement();
				}

				latch.countDown();
			});
		}

		boolean completed = latch.await(30, TimeUnit.SECONDS);
		executor.shutdownNow();
		assertThat(completed).isTrue();

		assertThat(successCount.get()).isEqualTo(REMAIN_COUNT);
		assertThat(fullCount.get()).isEqualTo(FAN_COUNT - REMAIN_COUNT);
		assertThat(otherFailCount.get()).isZero();

		// 잔여석이 모두 소진되어 추가 신청은 마감 처리되어야 한다
		assertThat(seatRepository.reserveAndSubmit(EVENT_ID, "late@example.com", "팬", LocalDateTime.now()).result())
			.isEqualTo(SeatReservationResult.SOLD_OUT);
	}
}
