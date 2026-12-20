package com.example.biasTalk.repository.event;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SoldOutEventCacheTest {

	private static final Duration TTL = Duration.ofSeconds(1);

	private MutableClock clock;
	private SoldOutEventCache cache;

	@BeforeEach
	void setUp() {
		clock = new MutableClock(Instant.parse("2026-11-23T03:00:00Z"));
		cache = new SoldOutEventCache(TTL, clock);
	}

	@DisplayName("마감 표시하지 않은 이벤트는 마감이 아니다")
	@Test
	void notSoldOutByDefault() {
		assertThat(cache.isSoldOut(1L)).isFalse();
	}

	@DisplayName("마감 표시한 이벤트는 TTL 동안 마감으로 판단한다")
	@Test
	void soldOutWithinTtl() {
		cache.markSoldOut(1L);

		clock.advance(Duration.ofMillis(999));

		assertThat(cache.isSoldOut(1L)).isTrue();
		assertThat(cache.isSoldOut(2L)).isFalse();
	}

	@DisplayName("TTL이 지나면 다시 마감이 아닌 것으로 판단한다 (Redis에 다시 확인)")
	@Test
	void expiresAfterTtl() {
		cache.markSoldOut(1L);

		clock.advance(TTL);

		assertThat(cache.isSoldOut(1L)).isFalse();
	}

	private static final class MutableClock extends Clock {
		private Instant now;

		MutableClock(Instant now) {
			this.now = now;
		}

		void advance(Duration duration) {
			now = now.plus(duration);
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}
	}
}
