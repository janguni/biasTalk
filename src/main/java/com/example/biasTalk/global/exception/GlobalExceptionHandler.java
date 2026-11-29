package com.example.biasTalk.global.exception;

import com.example.biasTalk.domain.exception.DomainException;
import com.example.biasTalk.domain.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 전역 예외 처리
 * <p>컨트롤러에서 발생한 예외를 ErrorResponse(code, message) 형태의 응답으로 변환한다.</p>
 * <p>JWT 인증 필터 등 컨트롤러 밖(필터)에서 발생한 예외는 처리하지 않는다.</p>
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

	/**
	 * 도메인 예외 → ErrorCode에 정의된 상태 코드로 응답
	 */
	@ExceptionHandler(DomainException.class)
	public ResponseEntity<ErrorResponse> handleDomainException(DomainException e) {
		ErrorCode errorCode = e.getErrorCode();
		log.info("도메인 예외 code={}, message={}", errorCode.getCode(), e.getMessage());
		return ResponseEntity.status(errorCode.getStatus())
			.body(new ErrorResponse(errorCode.getCode(), e.getMessage()));
	}

	/**
	 * 커맨드/엔티티 생성 시 값 검증 실패 → 400
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException e) {
		log.info("잘못된 입력값 message={}", e.getMessage());
		return badRequest(e.getMessage());
	}

	/**
	 * 요청 형식 오류 → 400
	 * <p>JSON 형식 오류, 날짜 형식 오류, 경로/파라미터 타입 불일치, 필수 파라미터 누락</p>
	 */
	@ExceptionHandler({
		HttpMessageNotReadableException.class,
		MethodArgumentTypeMismatchException.class,
		MissingServletRequestParameterException.class
	})
	public ResponseEntity<ErrorResponse> handleBadRequest(Exception e) {
		log.info("잘못된 요청 형식 message={}", e.getMessage());
		return badRequest(ErrorCode.INVALID_INPUT_VALUE.getMessage());
	}

	/**
	 * 없는 URL → 404
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(new ErrorResponse("C404", "요청한 경로를 찾을 수 없습니다."));
	}

	/**
	 * 그 외 예상하지 못한 예외 → 500
	 * <p>내부 정보가 노출되지 않도록 메시지는 고정 문구로 응답하고, 상세 내용은 로그로만 남긴다.</p>
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleException(Exception e) {
		log.error("처리되지 않은 예외", e);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			.body(new ErrorResponse("C500", "서버 오류가 발생했습니다."));
	}

	private ResponseEntity<ErrorResponse> badRequest(String message) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
			.body(new ErrorResponse(ErrorCode.INVALID_INPUT_VALUE.getCode(), message));
	}
}
