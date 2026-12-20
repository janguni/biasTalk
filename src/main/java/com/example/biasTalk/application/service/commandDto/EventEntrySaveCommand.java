package com.example.biasTalk.application.service.commandDto;

import java.time.LocalDateTime;

/**
 * 이벤트 신청 내역 저장 커맨드
 */
public record EventEntrySaveCommand(long eventId, String email, String nickname, int entryOrder, LocalDateTime appliedAt) {

	/**
	 * 필수 값 검증
	 */
	public EventEntrySaveCommand {
		if (eventId <= 0) {
			throw new IllegalArgumentException("이벤트 ID가 올바르지 않습니다: " + eventId);
		}
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("이메일이 없습니다.");
		}
		if (nickname == null || nickname.isBlank()) {
			throw new IllegalArgumentException("닉네임이 없습니다.");
		}
		if (entryOrder <= 0) {
			throw new IllegalArgumentException("이벤트 입장 순서가 올바르지 않습니다: " + entryOrder);
		}
		if (appliedAt == null) {
			throw new IllegalArgumentException("신청 일시가 없습니다.");
		}
	}
}
