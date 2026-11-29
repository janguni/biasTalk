package com.example.biasTalk.application.service.commandDto;

/**
 * 이벤트 신청 Command
 */
public record EventEntryCommand(Long eventId, Long fanId) {

	/**
	 * 필수 값 검증
	 */
	public EventEntryCommand {
		if (eventId == null || eventId <= 0) {
			throw new IllegalArgumentException("이벤트 ID가 올바르지 않습니다: " + eventId);
		}
		if (fanId == null || fanId <= 0) {
			throw new IllegalArgumentException("팬 ID가 올바르지 않습니다: " + fanId);
		}
	}
}
