package com.example.biasTalk.repository.fanchat;

import com.example.biasTalk.domain.fanchat.model.SeatReservation;
import com.example.biasTalk.domain.fanchat.model.SeatReservationResult;
import com.example.biasTalk.domain.fanchat.repository.FanChatSeatRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

/**
 * Redis 기반 팬 채팅 선착순 좌석 저장소
 */
@Repository
@Slf4j
public class RedisFanChatSeatRepository implements FanChatSeatRepository {

	private static final Duration FAN_CHAT_TTL = Duration.ofDays(7);
	private static final long ENTRY_STREAM_MAX_LENGTH = 100_000;

	private final RedisTemplate<String, String> redisTemplate;
	private final SoldOutFanChatCache soldOutFanChatCache;
	private final DefaultRedisScript<Long> reserveScript;

	public RedisFanChatSeatRepository(RedisTemplate<String, String> redisTemplate, SoldOutFanChatCache soldOutFanChatCache) {
		this.redisTemplate = redisTemplate;
		this.soldOutFanChatCache = soldOutFanChatCache;
		this.reserveScript = new DefaultRedisScript<>();
		this.reserveScript.setLocation(new ClassPathResource("scripts/FAN_CHAT_FCFS.lua"));
		this.reserveScript.setResultType(Long.class);
	}

	@Override
	public void open(long fanChatId, int capacity) {
		redisTemplate.opsForValue().set(FanChatRedisKeys.remainKey(fanChatId), String.valueOf(capacity), FAN_CHAT_TTL);

		log.info("fanChatId={} 좌석 오픈 (capacity={})", fanChatId, capacity);
	}

	@Override
	public void remove(long fanChatId) {
		redisTemplate.delete(List.of(
			FanChatRedisKeys.remainKey(fanChatId),
			FanChatRedisKeys.participantsKey(fanChatId)
		));

		log.info("fanChatId={} 좌석 제거", fanChatId);
	}

	@Override
	public SeatReservation reserveAndSubmit(long fanChatId, String email, String nickname, LocalDateTime appliedAt) {
		// 마감된 팬 채팅이면 Redis까지 가지 않고 바로 거절
		if (soldOutFanChatCache.isSoldOut(fanChatId)) {
			return SeatReservation.failed(SeatReservationResult.SOLD_OUT);
		}

		Long result = redisTemplate.execute(
			reserveScript,
			List.of(
				FanChatRedisKeys.participantsKey(fanChatId),
				FanChatRedisKeys.remainKey(fanChatId),
				FanChatRedisKeys.entryStreamKey()
			),
			email,
			String.valueOf(fanChatId),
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
				soldOutFanChatCache.markSoldOut(fanChatId);
				yield SeatReservation.failed(SeatReservationResult.SOLD_OUT);
			}
			case -2 -> SeatReservation.failed(SeatReservationResult.FAN_CHAT_NOT_FOUND);
			default -> throw new IllegalStateException("알 수 없는 Lua 스크립트 반환값: " + result);
		};
	}
}
