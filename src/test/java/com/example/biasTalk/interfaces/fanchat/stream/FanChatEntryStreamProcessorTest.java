package com.example.biasTalk.interfaces.fanchat.stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.biasTalk.application.service.commandService.FanChatEntrySaveCommandService;
import com.example.biasTalk.application.service.mapper.FanChatEntrySaveCommandMapperImpl;
import com.example.biasTalk.domain.fanchat.model.FanChatEntry;
import com.example.biasTalk.domain.exception.DomainException;
import com.example.biasTalk.domain.exception.ErrorCode;
import com.example.biasTalk.repository.fanchat.FanChatRedisKeys;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

class FanChatEntryStreamProcessorTest {

	private static final RecordId ID = RecordId.of("1700000000000-0");

	private FanChatEntrySaveCommandService saveService;
	private FanChatEntryDeadLetterPublisher deadLetterPublisher;
	private StreamOperations<String, Object, Object> streamOps;
	private FanChatEntryStreamProcessor processor;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		saveService = mock(FanChatEntrySaveCommandService.class);
		deadLetterPublisher = mock(FanChatEntryDeadLetterPublisher.class);
		StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
		streamOps = mock(StreamOperations.class);
		given(redisTemplate.opsForStream()).willReturn(streamOps);

		processor = new FanChatEntryStreamProcessor(
			saveService, new FanChatEntrySaveCommandMapperImpl(), deadLetterPublisher, redisTemplate);
	}

	private Map<String, String> validFields() {
		Map<String, String> fields = new HashMap<>();
		fields.put("fanChatId", "1");
		fields.put("email", "fan@example.com");
		fields.put("nickname", "팬");
		fields.put("entryOrder", "3");
		fields.put("appliedAt", "2026-11-23T12:00:00");
		return fields;
	}

	@DisplayName("저장에 성공하면 ACK 한다")
	@Test
	void ackWhenSaved() {
		boolean result = processor.process(ID, validFields());

		assertThat(result).isTrue();
		verify(streamOps).acknowledge(FanChatRedisKeys.entryStreamKey(), FanChatEntryStreamProcessor.GROUP, ID);
		verify(deadLetterPublisher, never()).publish(any(), any(), any());
	}

	@DisplayName("필수 값이 없으면 재처리하지 않고 dead letter 로 보낸다")
	@Test
	void deadLetterWhenFieldMissing() {
		Map<String, String> fields = validFields();
		fields.remove("fanChatId");

		boolean result = processor.process(ID, fields);

		assertThat(result).isTrue();
		verify(deadLetterPublisher).publish(eq(ID), eq(fields), anyString());
		verify(saveService, never()).saveEntry(any());
	}

	@DisplayName("형식이 잘못된 값이면 재처리하지 않고 dead letter 로 보낸다")
	@Test
	void deadLetterWhenFormatInvalid() {
		Map<String, String> fields = validFields();
		fields.put("appliedAt", "not-a-date");

		boolean result = processor.process(ID, fields);

		assertThat(result).isTrue();
		verify(deadLetterPublisher).publish(eq(ID), eq(fields), anyString());
	}

	@DisplayName("존재하지 않는 팬 채팅이면 재처리하지 않고 dead letter 로 보낸다")
	@Test
	void deadLetterWhenFanChatNotFound() {
		willThrow(new DomainException(ErrorCode.FAN_CHAT_NOT_FOUND)).given(saveService).saveEntry(any());

		boolean result = processor.process(ID, validFields());

		assertThat(result).isTrue();
		verify(deadLetterPublisher).publish(eq(ID), any(), eq(ErrorCode.FAN_CHAT_NOT_FOUND.getMessage()));
	}

	@DisplayName("일시적인 오류면 ACK 하지 않고 pending 으로 남겨 재처리한다")
	@Test
	void keepPendingWhenTemporaryFailure() {
		willThrow(new DataAccessResourceFailureException("DB 연결 실패")).given(saveService).saveEntry(any());

		boolean result = processor.process(ID, validFields());

		assertThat(result).isFalse();
		verify(deadLetterPublisher, never()).publish(any(), any(), any());
		verify(streamOps, never()).acknowledge(anyString(), anyString(), any(RecordId[].class));
	}

	private DataIntegrityViolationException constraintViolation(String constraintName) {
		ConstraintViolationException cause =
			new ConstraintViolationException("제약 위반", new SQLException("제약 위반"), constraintName);
		return new DataIntegrityViolationException("제약 위반", cause);
	}

	@DisplayName("(fanChatId, email) 유니크 제약 위반이면 이미 저장된 것으로 보고 ACK 한다")
	@Test
	void ackWhenDuplicateEntry() {
		willThrow(constraintViolation("fan_chat_entry." + FanChatEntry.UK_FAN_CHAT_EMAIL)).given(saveService).saveEntry(any());

		boolean result = processor.process(ID, validFields());

		assertThat(result).isTrue();
		verify(streamOps).acknowledge(FanChatRedisKeys.entryStreamKey(), FanChatEntryStreamProcessor.GROUP, ID);
		verify(deadLetterPublisher, never()).publish(any(), any(), any());
	}

	@DisplayName("유니크 외의 무결성 위반(FK 등)이면 재처리하지 않고 dead letter 로 보낸다")
	@Test
	void deadLetterWhenOtherIntegrityViolation() {
		willThrow(constraintViolation("fk_fan_chat_entry_fan_chat")).given(saveService).saveEntry(any());

		boolean result = processor.process(ID, validFields());

		assertThat(result).isTrue();
		verify(deadLetterPublisher).publish(eq(ID), any(), anyString());
		verify(streamOps, never()).acknowledge(anyString(), anyString(), any(RecordId[].class));
	}
}
