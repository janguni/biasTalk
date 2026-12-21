package com.example.testData;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import java.time.LocalDateTime;
import org.springframework.test.util.ReflectionTestUtils;

public class FanChatInfoTestData {

	public final static long adminId = 1L;
	public final static String celebrityEntryCode = "hashed-code";
	public final static String fanChatName = "대화";
	public final static LocalDateTime fanChatStartDate = LocalDateTime.now().plusDays(1);
	public final static int maxFanCount = 10;
	public final static int maxMinutePerFan = 3;

	public static FanChatInfo getFanChatInfo(long fanChatId) {
		Celebrity celebrity = CelebrityTestData.getCelebrity(1L);

		FanChatInfo fanChatInfo = FanChatInfo.createFanChatInfo(celebrity, adminId, fanChatName, fanChatStartDate, maxFanCount, maxMinutePerFan, celebrityEntryCode);

		ReflectionTestUtils.setField(fanChatInfo, "id", fanChatId);
		return fanChatInfo;
	}

}
