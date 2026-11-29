package com.example.biasTalk.global.exception;

/**
 * 에러 응답 DTO
 * @param code 에러 코드 (ErrorCode.code)
 * @param message 에러 메시지
 */
public record ErrorResponse(String code, String message) {
}
