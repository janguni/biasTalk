package com.example.biasTalk.interfaces.fanchat.dto;

/**
 * 팬 채팅 신청 요청 DTO
 * @param email 이메일
 * @param nickname 닉네임
 */
public record FanChatEntryReqDto(String email, String nickname) {
}
