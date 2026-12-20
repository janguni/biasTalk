package com.example.biasTalk.domain.fanchat.model;

/**
 * 선착순 좌석 선점 결과
 */
public enum SeatReservationResult {
	/** 선점 성공 (잔여석 1 차감) */
	RESERVED,
	/** 이미 선점한 팬 */
	ALREADY_RESERVED,
	/** 잔여석 없음 (선착순 마감) */
	SOLD_OUT,
	/** 좌석이 열리지 않은 팬 채팅 */
	FAN_CHAT_NOT_FOUND
}
