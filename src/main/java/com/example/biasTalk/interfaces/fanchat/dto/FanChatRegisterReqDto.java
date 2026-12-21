package com.example.biasTalk.interfaces.fanchat.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * 팬 채팅 생성 요청 DTO
 * @param celebrityId 연예인 ID
 * @param adminId 등록하는 관리자 ID
 * @param fanChatName 팬 채팅 명
 * @param beginDateTime 팬 채팅 시작 일시 (yyyy-MM-dd HH:mm)
 * @param maxFanCount 최대 참여 가능 팬 수
 * @param maxMinutePerFan 팬 당 최대 대화 시간(분)
 */
public record FanChatRegisterReqDto(
    Long celebrityId,
    Long adminId,
    String fanChatName,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm", timezone = "Asia/Seoul")
    LocalDateTime beginDateTime,
    Integer maxFanCount,
    Integer maxMinutePerFan
) {
}
