package com.example.biasTalk.application.service.commandDto;

import java.time.LocalDateTime;

public record EventRegisterCommand(
	String eventName,
	LocalDateTime beginDateTime,
	int maxFanCount,
	int maxMinutePerFan
	) {
}
