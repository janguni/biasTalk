package com.example.biasTalk.application.service.commandDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class FanChatEntryCommandTest {

	@DisplayName("이메일은 공백을 없애고 소문자로 바꾸고, 닉네임은 공백을 없앤다")
	@Test
	void normalize() {
		FanChatEntryCommand command = new FanChatEntryCommand(1L, " Fan.One+1@Example.COM ", " 팬1 ");

		assertThat(command.email()).isEqualTo("fan.one+1@example.com");
		assertThat(command.nickname()).isEqualTo("팬1");
	}

	@DisplayName("이메일이 없거나 형식이 잘못되면 신청할 수 없다")
	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"", " ", "fan", "fan@", "@example.com", "fan@example", "fan one@example.com", "fan@@example.com", "한글@example.com"})
	void invalidEmail(String email) {
		assertThatIllegalArgumentException().isThrownBy(() -> new FanChatEntryCommand(1L, email, "팬"))
			.withMessageContaining("이메일");
	}

	@DisplayName("이메일이 254자를 넘으면 신청할 수 없다")
	@Test
	void tooLongEmail() {
		String domain = "@example.com";
		assertThat(new FanChatEntryCommand(1L, "a".repeat(254 - domain.length()) + domain, "팬").email()).hasSize(254);
		assertThatIllegalArgumentException()
			.isThrownBy(() -> new FanChatEntryCommand(1L, "a".repeat(255 - domain.length()) + domain, "팬"));
	}

	@DisplayName("닉네임이 없거나 12자를 넘으면 신청할 수 없다")
	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"", " ", "1234567890123"})
	void invalidNickname(String nickname) {
		assertThatIllegalArgumentException().isThrownBy(() -> new FanChatEntryCommand(1L, "fan@example.com", nickname))
			.withMessageContaining("닉네임");
	}
}
