package com.example.biasTalk.repository.event;

/**
 * 이벤트 관련 Redis 키 생성 Util
 */
public final class EventRedisKeys {

	private EventRedisKeys() {
	}

	/** 참여자 (Set) */
	public static String participantsKey(long eventId) {
		return "event:" + eventId + ":participants";
	}

	/** 남은 자리 수 (String, DECR로 차감) */
	public static String remainKey(long eventId) {
		return "event:" + eventId + ":remain";
	}

	/** 신청 내역 저장 요청 (Stream) */
	public static String entryStreamKey() {
		return "event:entry:stream";
	}

	/** 처리 실패한 신청 내역 (Stream, dead letter) */
	public static String entryDeadLetterStreamKey() {
		return "event:entry:stream:dlq";
	}
}
