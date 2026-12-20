package com.example.biasTalk.repository.fanchat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * 마감된 팬 채팅을 서버 메모리에 잠깐 기억하는 캐시
 * <p>마감 이후 몰리는 신청 요청을 Redis까지 보내지 않고 바로 거절하기 위해 사용한다.</p>
 * <p>취소 등으로 자리가 다시 생길 수 있으므로 짧은 시간(TTL)만 기억한다.</p>
 * <p>서버(인스턴스)마다 따로 가지므로, 서버당 TTL마다 최대 1번만 Redis에 확인하게 된다.</p>
 */
@Component
public class SoldOutFanChatCache {

	private static final Duration DEFAULT_TTL = Duration.ofSeconds(1);

	private final Map<Long, Instant> soldOutUntil = new ConcurrentHashMap<>();
	private final Duration ttl;
	private final Clock clock;

	public SoldOutFanChatCache() {
		this(DEFAULT_TTL, Clock.systemUTC());
	}

	SoldOutFanChatCache(Duration ttl, Clock clock) {
		this.ttl = ttl;
		this.clock = clock;
	}

	/**
	 * 마감으로 기억하고 있는 팬 채팅인지 확인
	 */
	public boolean isSoldOut(long fanChatId) {
		Instant until = soldOutUntil.get(fanChatId);
		if (until == null) {
			return false;
		}
		if (clock.instant().isBefore(until)) {
			return true;
		}
		soldOutUntil.remove(fanChatId, until); // 만료된 항목 정리
		return false;
	}

	/**
	 * 팬 채팅을 마감으로 기억 (TTL 동안)
	 */
	public void markSoldOut(long fanChatId) {
		soldOutUntil.put(fanChatId, clock.instant().plus(ttl));
	}
}
