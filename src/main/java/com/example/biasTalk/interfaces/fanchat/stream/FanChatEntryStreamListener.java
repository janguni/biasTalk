package com.example.biasTalk.interfaces.fanchat.stream;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

/**
 * 신청 내역 스트림 리스너
 * <p>StreamMessageListenerContainer가 새 메시지를 가져올 때마다 호출한다.</p>
 */
@Component
@RequiredArgsConstructor
public class FanChatEntryStreamListener implements StreamListener<String, MapRecord<String, String, String>> {

	private final FanChatEntryStreamProcessor processor;

	@Override
	public void onMessage(MapRecord<String, String, String> message) {
		processor.process(message.getId(), message.getValue());
	}
}
