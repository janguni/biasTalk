package com.example.biasTalk.application.service.commandDto;

import java.time.LocalDateTime;

/**
 * 이벤트 신청 내역 저장 커맨드
 */
public record EventEntrySaveCommand(long eventId, long fanId, int entryOrder, LocalDateTime appliedAt) {

	/**
	 * 필수 값 검증
	 */
	public EventEntrySaveCommand {
		if (eventId <= 0) {
			throw new IllegalArgumentException("이벤트 ID가 올바르지 않습니다: " + eventId);
		}
		if (fanId <= 0) {
			throw new IllegalArgumentException("팬 Id가 올바르지 않습니다: " + fanId);
		}
		if (entryOrder <= 0) {
			throw new IllegalArgumentException("이벤트 입장 순서가 올바르지 않습니다: " + entryOrder);
		}
		if (appliedAt == null) {
			throw new IllegalArgumentException("신청 일시가 없습니다.");
		}
	}
}
