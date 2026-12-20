package com.example.biasTalk.interfaces.event.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * 이벤트 생성 요청 DTO
 * @param celebrityId 연예인 ID
 * @param eventName 이벤트 명
 * @param beginDateTime 이벤트 시작 일시 (yyyy-MM-dd HH:mm)
 * @param maxFanCount 최대 참여 가능 팬 수
 * @param maxMinutePerFan 팬 당 최대 대화 시간(분)
 */
public record EventRegisterReqDto(
    Long celebrityId,
    String eventName,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm", timezone = "Asia/Seoul")
    LocalDateTime beginDateTime,
    Integer maxFanCount,
    Integer maxMinutePerFan
) {
}
