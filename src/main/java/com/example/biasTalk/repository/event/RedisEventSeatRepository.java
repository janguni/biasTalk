package com.example.biasTalk.repository.event;

import com.example.biasTalk.domain.event.model.SeatReservation;
import com.example.biasTalk.domain.event.model.SeatReservationResult;
import com.example.biasTalk.domain.event.repository.EventSeatRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

/**
 * Redis 기반 이벤트 선착순 좌석 저장소
 */
@Repository
@Slf4j
public class RedisEventSeatRepository implements EventSeatRepository {

	private static final Duration EVENT_TTL = Duration.ofDays(7);
	private static final long ENTRY_STREAM_MAX_LENGTH = 100_000;

	private final RedisTemplate<String, String> redisTemplate;
	private final SoldOutEventCache soldOutEventCache;
	private final DefaultRedisScript<Long> reserveScript;

	public RedisEventSeatRepository(RedisTemplate<String, String> redisTemplate, SoldOutEventCache soldOutEventCache) {
		this.redisTemplate = redisTemplate;
		this.soldOutEventCache = soldOutEventCache;
		this.reserveScript = new DefaultRedisScript<>();
		this.reserveScript.setLocation(new ClassPathResource("scripts/EVENT_FCFS.lua"));
		this.reserveScript.setResultType(Long.class);
	}

	@Override
	public void open(long eventId, int capacity) {
		redisTemplate.opsForValue().set(EventRedisKeys.remainKey(eventId), String.valueOf(capacity), EVENT_TTL);

		log.info("eventId={} 좌석 오픈 (capacity={})", eventId, capacity);
	}

	@Override
	public void remove(long eventId) {
		redisTemplate.delete(List.of(
			EventRedisKeys.remainKey(eventId),
			EventRedisKeys.participantsKey(eventId)
		));

		log.info("eventId={} 좌석 제거", eventId);
	}

	@Override
	public SeatReservation reserveAndSubmit(long eventId, String email, String nickname, LocalDateTime appliedAt) {
		// 마감된 이벤트면 Redis까지 가지 않고 바로 거절
		if (soldOutEventCache.isSoldOut(eventId)) {
			return SeatReservation.failed(SeatReservationResult.SOLD_OUT);
		}

		Long result = redisTemplate.execute(
			reserveScript,
			List.of(
				EventRedisKeys.participantsKey(eventId),
				EventRedisKeys.remainKey(eventId),
				EventRedisKeys.entryStreamKey()
			),
			email,
			String.valueOf(eventId),
			appliedAt.toString(),
			String.valueOf(ENTRY_STREAM_MAX_LENGTH),
			nickname
		);

		if (result == null) {
			throw new IllegalStateException("Lua 스크립트 반환값이 없습니다.");
		}

		if (result >= 1) {
			return SeatReservation.reserved(result.intValue());
		}

		return switch (result.intValue()) {
			case 0 -> SeatReservation.failed(SeatReservationResult.ALREADY_RESERVED);
			case -1 -> {
				soldOutEventCache.markSoldOut(eventId);
				yield SeatReservation.failed(SeatReservationResult.SOLD_OUT);
			}
			case -2 -> SeatReservation.failed(SeatReservationResult.EVENT_NOT_FOUND);
			default -> throw new IllegalStateException("알 수 없는 Lua 스크립트 반환값: " + result);
		};
	}
}
