package com.example.biasTalk.application.service.commandDto;

import java.time.LocalDateTime;

/**
 * 이벤트 등록 커맨드
 */
public record EventRegisterCommand(
	String eventName,
	LocalDateTime beginDateTime,
	int maxFanCount,
	int maxMinutePerFan) {

	/**
	 * 필수 값 검증
	 * <p>요청에 값이 없으면 매퍼가 숫자는 0, 객체는 null 로 채우므로 함께 걸러진다.</p>
	 */
	public EventRegisterCommand {
		if (eventName == null || eventName.isBlank()) {
			throw new IllegalArgumentException("이벤트 명이 없습니다.");
		}
		if (beginDateTime == null) {
			throw new IllegalArgumentException("이벤트 시작 일시가 없습니다.");
		}
		if (maxFanCount <= 0) {
			throw new IllegalArgumentException("최대 참여 가능 팬 수가 올바르지 않습니다: " + maxFanCount);
		}
		if (maxMinutePerFan <= 0) {
			throw new IllegalArgumentException("팬 당 최대 대화 시간이 올바르지 않습니다: " + maxMinutePerFan);
		}
	}
}
