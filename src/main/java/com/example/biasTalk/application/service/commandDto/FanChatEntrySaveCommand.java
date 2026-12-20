package com.example.biasTalk.application.service.commandDto;

import java.time.LocalDateTime;

/**
 * 팬 채팅 신청 내역 저장 커맨드
 */
public record FanChatEntrySaveCommand(long fanChatId, String email, String nickname, int entryOrder, LocalDateTime appliedAt) {

	/**
	 * 필수 값 검증
	 */
	public FanChatEntrySaveCommand {
		if (fanChatId <= 0) {
			throw new IllegalArgumentException("팬 채팅 ID가 올바르지 않습니다: " + fanChatId);
		}
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("이메일이 없습니다.");
		}
		if (nickname == null || nickname.isBlank()) {
			throw new IllegalArgumentException("닉네임이 없습니다.");
		}
		if (entryOrder <= 0) {
			throw new IllegalArgumentException("팬 채팅 입장 순서가 올바르지 않습니다: " + entryOrder);
		}
		if (appliedAt == null) {
			throw new IllegalArgumentException("신청 일시가 없습니다.");
		}
	}
}
