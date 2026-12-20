package com.example.biasTalk.repository.fanchat;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.biasTalk.domain.fanchat.model.SeatReservation;
import com.example.biasTalk.domain.fanchat.model.SeatReservationResult;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class RedisFanChatSeatRepositoryTest {

	@Container
	static GenericContainer<?> redisContainer = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
		.withExposedPorts(6379);

	private static LettuceConnectionFactory connectionFactory;
	private static RedisTemplate<String, String> redisTemplate;
	private RedisFanChatSeatRepository seatRepository;

	@BeforeAll
	static void setUpRedis() {
		connectionFactory = new LettuceConnectionFactory(redisContainer.getHost(), redisContainer.getMappedPort(6379));
		connectionFactory.afterPropertiesSet();

		redisTemplate = new RedisTemplate<>();
		redisTemplate.setConnectionFactory(connectionFactory);
		redisTemplate.setKeySerializer(new StringRedisSerializer());
		redisTemplate.setValueSerializer(new StringRedisSerializer());
		redisTemplate.setHashKeySerializer(new StringRedisSerializer());
		redisTemplate.setHashValueSerializer(new StringRedisSerializer());
		redisTemplate.afterPropertiesSet();
	}

	@AfterAll
	static void tearDownRedis() {
		connectionFactory.destroy();
	}

	@BeforeEach
	void cleanRedis() {
		redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
		// 테스트마다 마감 캐시를 새로 만들어 이전 테스트의 마감 상태가 남지 않게 한다
		seatRepository = new RedisFanChatSeatRepository(redisTemplate, new SoldOutFanChatCache());
	}

	private static final LocalDateTime APPLIED_AT = LocalDateTime.of(2026, 11, 23, 12, 0);

	private static String emailOf(long fanNo) {
		return "fan" + fanNo + "@example.com";
	}

	private SeatReservation reserve(long fanChatId, long fanNo) {
		return seatRepository.reserveAndSubmit(fanChatId, emailOf(fanNo), "팬" + fanNo, APPLIED_AT);
	}

	private List<MapRecord<String, Object, Object>> streamRecords() {
		return redisTemplate.opsForStream().range(FanChatRedisKeys.entryStreamKey(), Range.unbounded());
	}

	private String remainOf(long fanChatId) {
		return redisTemplate.opsForValue().get(FanChatRedisKeys.remainKey(fanChatId));
	}

	@DisplayName("좌석을 오픈하면 잔여석과 TTL이 설정된다")
	@Test
	void openSetsRemainWithTtl() {
		seatRepository.open(1L, 5);

		assertThat(remainOf(1L)).isEqualTo("5");
		assertThat(redisTemplate.getExpire(FanChatRedisKeys.remainKey(1L))).isPositive();
	}

	@DisplayName("좌석을 제거하면 잔여석과 참여자 정보가 모두 삭제된다")
	@Test
	void removeDeletesAllKeys() {
		seatRepository.open(1L, 5);
		reserve(1L, 100L);

		seatRepository.remove(1L);

		assertThat(redisTemplate.hasKey(FanChatRedisKeys.remainKey(1L))).isFalse();
		assertThat(redisTemplate.hasKey(FanChatRedisKeys.participantsKey(1L))).isFalse();
	}

	@DisplayName("잔여석이 있으면 선점에 성공하고 잔여석이 1 감소한다")
	@Test
	void reserveSucceedsWhenRemainAvailable() {
		seatRepository.open(1L, 5);

		SeatReservation reservation = reserve(1L, 100L);

		assertThat(reservation.result()).isEqualTo(SeatReservationResult.RESERVED);
		assertThat(reservation.entryOrder()).isEqualTo(1);
		assertThat(remainOf(1L)).isEqualTo("4");
	}

	@DisplayName("선점에 성공하면 신청 내역이 스트림에 적재된다")
	@Test
	void reserveAppendsEntryToStream() {
		seatRepository.open(1L, 5);

		reserve(1L, 100L);
		reserve(1L, 200L);

		List<MapRecord<String, Object, Object>> records = streamRecords();
		assertThat(records).hasSize(2);
		assertThat(records.get(1).getValue()).isEqualTo(Map.of(
			"fanChatId", "1",
			"email", emailOf(200L),
			"nickname", "팬200",
			"entryOrder", "2",
			"appliedAt", APPLIED_AT.toString()
		));
	}

	@DisplayName("선점에 실패하면 스트림에 적재되지 않는다")
	@Test
	void failedReserveDoesNotAppendToStream() {
		seatRepository.open(1L, 1);
		reserve(1L, 100L);

		reserve(1L, 100L); // 중복
		reserve(1L, 200L); // 마감
		reserve(999L, 300L); // 팬 채팅 없음

		assertThat(streamRecords()).hasSize(1);
	}

	@DisplayName("참여자 Set의 TTL이 잔여석 키와 같이 설정된다")
	@Test
	void reserveSyncsParticipantsTtl() {
		seatRepository.open(1L, 5);

		reserve(1L, 100L);

		assertThat(redisTemplate.getExpire(FanChatRedisKeys.participantsKey(1L))).isPositive();
	}

	@DisplayName("같은 이메일로 다시 선점하면 ALREADY_RESERVED를 반환하고 잔여석은 그대로다")
	@Test
	void reserveTwiceReturnsAlreadyReserved() {
		seatRepository.open(1L, 5);
		reserve(1L, 100L);

		SeatReservation reservation = reserve(1L, 100L);

		assertThat(reservation.result()).isEqualTo(SeatReservationResult.ALREADY_RESERVED);
		assertThat(remainOf(1L)).isEqualTo("4");
	}

	@DisplayName("잔여석이 0이면 SOLD_OUT을 반환한다")
	@Test
	void reserveReturnsSoldOutWhenNoRemain() {
		seatRepository.open(1L, 0);

		assertThat(reserve(1L, 100L).result()).isEqualTo(SeatReservationResult.SOLD_OUT);
	}

	@DisplayName("좌석이 열리지 않은 팬 채팅이면 FAN_CHAT_NOT_FOUND를 반환한다")
	@Test
	void reserveReturnsFanChatNotFoundWhenNotOpened() {
		assertThat(reserve(999L, 100L).result()).isEqualTo(SeatReservationResult.FAN_CHAT_NOT_FOUND);
	}

	@DisplayName("한 번 마감되면 TTL 동안은 Redis에 확인하지 않고 바로 SOLD_OUT을 반환한다")
	@Test
	void soldOutIsCachedLocally() {
		seatRepository.open(1L, 0);
		assertThat(reserve(1L, 100L).result()).isEqualTo(SeatReservationResult.SOLD_OUT);

		// Redis에 자리가 다시 생겨도 캐시 TTL 동안은 마감으로 응답 (Redis 호출 안 함)
		seatRepository.open(1L, 5);

		assertThat(reserve(1L, 200L).result()).isEqualTo(SeatReservationResult.SOLD_OUT);
		assertThat(remainOf(1L)).isEqualTo("5");
	}

	@DisplayName("동시 요청 시 잔여석 수만큼만 선점에 성공한다")
	@Test
	void concurrentReserveOnlySucceedsUpToRemain() throws InterruptedException {
		long fanChatId = 1L;
		int remain = 10;
		int requestCount = 50;
		seatRepository.open(fanChatId, remain);

		ExecutorService executor = Executors.newFixedThreadPool(requestCount);
		CountDownLatch ready = new CountDownLatch(requestCount);
		CountDownLatch start = new CountDownLatch(1);
		CountDownLatch done = new CountDownLatch(requestCount);
		AtomicInteger successCount = new AtomicInteger();
		AtomicInteger soldOutCount = new AtomicInteger();
		java.util.Set<Integer> orders = java.util.concurrent.ConcurrentHashMap.newKeySet();

		for (int i = 0; i < requestCount; i++) {
			long fanNo = i + 1L;
			executor.execute(() -> {
				ready.countDown();
				try {
					start.await();
					SeatReservation reservation = reserve(fanChatId, fanNo);
					if (reservation.result() == SeatReservationResult.RESERVED) {
						successCount.incrementAndGet();
						orders.add(reservation.entryOrder());
					} else if (reservation.result() == SeatReservationResult.SOLD_OUT) {
						soldOutCount.incrementAndGet();
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				} finally {
					done.countDown();
				}
			});
		}

		assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
		start.countDown();
		assertThat(done.await(30, TimeUnit.SECONDS)).isTrue();
		executor.shutdown();

		assertThat(successCount.get()).isEqualTo(remain);
		assertThat(soldOutCount.get()).isEqualTo(requestCount - remain);
		assertThat(remainOf(fanChatId)).isEqualTo("0");
		// 입장 순서는 1 ~ remain 까지 겹치지 않게 부여된다
		assertThat(orders).containsExactlyInAnyOrderElementsOf(java.util.stream.IntStream.rangeClosed(1, remain).boxed().toList());
		assertThat(streamRecords()).hasSize(remain);
	}
}
