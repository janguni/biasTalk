package com.example.biasTalk.repository.fanchat;

/**
 * 팬 채팅 관련 Redis 키 생성 Util
 */
public final class FanChatRedisKeys {

	private FanChatRedisKeys() {
	}

	/** 참여자 (Set) */
	public static String participantsKey(long fanChatId) {
		return "fan-chat:" + fanChatId + ":participants";
	}

	/** 남은 자리 수 (String, DECR로 차감) */
	public static String remainKey(long fanChatId) {
		return "fan-chat:" + fanChatId + ":remain";
	}

	/** 신청 내역 저장 요청 (Stream) */
	public static String entryStreamKey() {
		return "fan-chat:entry:stream";
	}

	/** 처리 실패한 신청 내역 (Stream, dead letter) */
	public static String entryDeadLetterStreamKey() {
		return "fan-chat:entry:stream:dlq";
	}
}
