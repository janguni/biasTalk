package com.example.biasTalk.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.biasTalk.application.service.commandService.EntryCodeGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;

class EntryCodeGeneratorTest {

	@RepeatedTest(20)
	@DisplayName("입장 코드는 헷갈리는 글자를 뺀 영문 대문자와 숫자 8자리다")
	void generate() {
		assertThat(new EntryCodeGenerator().generate()).matches("[A-HJ-NP-Z2-9]{8}");
	}
}
