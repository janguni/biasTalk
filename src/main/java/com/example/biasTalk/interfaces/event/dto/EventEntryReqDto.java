package com.example.biasTalk.interfaces.event.dto;

/**
 * 이벤트 신청 요청 DTO
 * @param email 이메일
 * @param nickname 닉네임
 */
public record EventEntryReqDto(String email, String nickname) {
}
