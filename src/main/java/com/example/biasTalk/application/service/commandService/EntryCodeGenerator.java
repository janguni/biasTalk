package com.example.biasTalk.application.service.commandService;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

/**
 * 입장 코드 생성
 * <p>영문 대문자와 숫자 8자리. 헷갈리기 쉬운 0, O, 1, I 는 쓰지 않는다.</p>
 */
@Component
public class EntryCodeGenerator {

	private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
	private static final int CODE_LENGTH = 8;

	private final SecureRandom random = new SecureRandom();

	public String generate() {
		StringBuilder code = new StringBuilder(CODE_LENGTH);
		for (int i = 0; i < CODE_LENGTH; i++) {
			code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
		}
		return code.toString();
	}
}
