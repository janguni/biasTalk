package com.example.biasTalk.global.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.biasTalk.domain.exception.DomainException;
import com.example.biasTalk.domain.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

	private MockMvc mockMvc;

	@RestController
	static class TestController {

		@GetMapping("/domain")
		void domain() {
			throw new DomainException(ErrorCode.FAN_CHAT_ENTRY_FULL);
		}

		@GetMapping("/illegal")
		void illegal() {
			throw new IllegalArgumentException("팬 채팅 ID가 올바르지 않습니다: 0");
		}

		@GetMapping("/path/{id}")
		void path(@PathVariable Long id) {
		}

		@GetMapping("/unexpected")
		void unexpected() {
			throw new IllegalStateException("내부 정보");
		}
	}

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
			.setControllerAdvice(new GlobalExceptionHandler())
			.build();
	}

	@DisplayName("DomainException 은 ErrorCode 의 상태 코드와 코드로 응답한다")
	@Test
	void domainException() throws Exception {
		mockMvc.perform(get("/domain"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("E004"))
			.andExpect(jsonPath("$.message").value("팬 채팅 정원이 마감되었습니다."));
	}

	@DisplayName("IllegalArgumentException 은 400 과 예외 메시지로 응답한다")
	@Test
	void illegalArgumentException() throws Exception {
		mockMvc.perform(get("/illegal"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("C001"))
			.andExpect(jsonPath("$.message").value("팬 채팅 ID가 올바르지 않습니다: 0"));
	}

	@DisplayName("경로 변수 타입이 맞지 않으면 400 으로 응답한다")
	@Test
	void typeMismatch() throws Exception {
		mockMvc.perform(get("/path/abc"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("C001"));
	}

	@DisplayName("예상하지 못한 예외는 500 과 고정 메시지로 응답한다 (내부 메시지 노출 X)")
	@Test
	void unexpectedException() throws Exception {
		mockMvc.perform(get("/unexpected"))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.code").value("C500"))
			.andExpect(jsonPath("$.message").value("서버 오류가 발생했습니다."));
	}
}
