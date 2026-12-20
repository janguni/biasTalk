package com.example.biasTalk.domain.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // Common
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "C001", "잘못된 입력값입니다."),

    // Celebrity
    CELEBRITY_NOT_FOUND(HttpStatus.NOT_FOUND, "M002", "셀럽을 찾을 수 없습니다."),

    // FanChat
    FAN_CHAT_NOT_FOUND(HttpStatus.NOT_FOUND, "E001", "팬 채팅을 찾을 수 없습니다."),
    FAN_CHAT_ALREADY_EXISTS(HttpStatus.CONFLICT, "E002", "이미 등록된 팬 채팅 일정과 겹칩니다. (겹치는 팬 채팅: %s)"),
    ALREADY_APPLIED_ENTRY(HttpStatus.CONFLICT, "E003", "이미 신청한 팬 채팅입니다."),
    FAN_CHAT_ENTRY_FULL(HttpStatus.CONFLICT, "E004", "팬 채팅 정원이 마감되었습니다.")
    ;

    private final HttpStatus status;
    private final String code;
    private final String message;
}
