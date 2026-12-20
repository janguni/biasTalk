package com.example.testData;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChat;
import java.time.LocalDateTime;
import org.springframework.test.util.ReflectionTestUtils;

public class FanChatTestData {

	public final static String fanChatName = "대화";
	public final static LocalDateTime fanChatStartDate = LocalDateTime.of(2026, 9, 5, 13, 0);
	public final static int maxFanCount = 10;
	public final static int maxMinutePerFan = 3;

	public static FanChat getFanChat(long fanChatId) {
		Celebrity celebrity = CelebrityTestData.getCelebrity(1L);

		FanChat fanChat = FanChat.createFanChat(celebrity, fanChatName, fanChatStartDate, maxFanCount, maxMinutePerFan);

		ReflectionTestUtils.setField(fanChat, "id", fanChatId);
		return fanChat;
	}

}
