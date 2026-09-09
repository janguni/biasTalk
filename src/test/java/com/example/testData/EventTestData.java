package com.example.testData;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.fan.model.Fan;
import java.time.LocalDateTime;
import org.springframework.test.util.ReflectionTestUtils;

public class EventTestData {

	public final static String eventName = "대화";
	public final static LocalDateTime eventStartDate = LocalDateTime.of(2026, 9, 5, 13, 0);
	public final static int maxFanCount = 10;
	public final static int maxMinutePerFan = 3;

	public static Event getEvent(long eventId) {
		Celebrity celebrity = CelebrityTestData.getCelebrity(1L);

		Event event = Event.createEvent(celebrity, eventName, eventStartDate, maxFanCount, maxMinutePerFan);

		ReflectionTestUtils.setField(event, "id", eventId);
		return event;
	}

}
