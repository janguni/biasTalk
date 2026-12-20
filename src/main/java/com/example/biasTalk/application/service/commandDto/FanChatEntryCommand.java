package com.example.biasTalk.application.service.commandDto;

import com.example.biasTalk.domain.fanchat.model.FanChatEntry;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 팬 채팅 신청 Command
 * @param fanChatId 팬 채팅 ID
 * @param email 이메일 (앞뒤 공백을 없애고 소문자로 바꿔, 대소문자만 다른 이메일도 같은 신청자로 본다)
 * @param nickname 닉네임 (앞뒤 공백 제거)
 */
public record FanChatEntryCommand(Long fanChatId, String email, String nickname) {

	private static final Pattern EMAIL_PATTERN = Pattern.compile("[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}");

	/**
	 * 필수 값 검증
	 * <p>좌석을 선점한 뒤 저장에 실패하지 않도록, DB에 저장할 수 없는 값은 여기서 모두 거른다.</p>
	 * <p>이메일은 개인정보이므로 예외 메시지에 넣지 않는다.</p>
	 */
	public FanChatEntryCommand {
		if (fanChatId == null || fanChatId <= 0) {
			throw new IllegalArgumentException("팬 채팅 ID가 올바르지 않습니다: " + fanChatId);
		}
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("이메일이 없습니다.");
		}
		if (nickname == null || nickname.isBlank()) {
			throw new IllegalArgumentException("닉네임이 없습니다.");
		}

		email = email.strip().toLowerCase(Locale.ROOT);
		nickname = nickname.strip();

		if (email.length() > FanChatEntry.MAX_EMAIL_LENGTH || !EMAIL_PATTERN.matcher(email).matches()) {
			throw new IllegalArgumentException("이메일 형식이 올바르지 않습니다.");
		}
		if (nickname.length() > FanChatEntry.MAX_NICKNAME_LENGTH) {
			throw new IllegalArgumentException("닉네임은 " + FanChatEntry.MAX_NICKNAME_LENGTH + "자 이하여야 합니다.");
		}
	}
}
