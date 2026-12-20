package com.example.biasTalk.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.biasTalk.application.service.commandDto.EventEntrySaveCommand;
import com.example.biasTalk.application.service.commandService.EventEntrySaveCommandService;
import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.model.EventEntry;
import com.example.biasTalk.domain.event.repository.EventEntryRepository;
import com.example.biasTalk.domain.event.repository.EventRepository;
import com.example.biasTalk.domain.exception.DomainException;
import com.example.biasTalk.domain.exception.ErrorCode;
import com.example.biasTalk.domain.fan.model.Fan;
import com.example.biasTalk.domain.fan.repository.FanRepository;
import com.example.biasTalk.enums.EventEntryStatus;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class EventEntrySaveCommandServiceTest {

	private static final LocalDateTime APPLIED_AT = LocalDateTime.of(2026, 11, 23, 12, 0);
	private static final EventEntrySaveCommand COMMAND = new EventEntrySaveCommand(1L, 100L, 3, APPLIED_AT);

	private EventEntryRepository eventEntryRepository;
	private EventRepository eventRepository;
	private FanRepository fanRepository;
	private EventEntrySaveCommandService service;

	@BeforeEach
	void setUp() {
		eventEntryRepository = mock(EventEntryRepository.class);
		eventRepository = mock(EventRepository.class);
		fanRepository = mock(FanRepository.class);
		service = new EventEntrySaveCommandService(eventEntryRepository, eventRepository, fanRepository);
	}

	@DisplayName("메시지 내용대로 신청 내역을 저장한다")
	@Test
	void saveEntry() {
		Event event = mock(Event.class);
		Fan fan = mock(Fan.class);
		given(eventEntryRepository.existsByEventIdAndFanId(1L, 100L)).willReturn(false);
		given(eventRepository.findById(1L)).willReturn(Optional.of(event));
		given(fanRepository.findById(100L)).willReturn(Optional.of(fan));

		service.saveEntry(COMMAND);

		ArgumentCaptor<EventEntry> captor = ArgumentCaptor.forClass(EventEntry.class);
		verify(eventEntryRepository).save(captor.capture());
		EventEntry saved = captor.getValue();
		assertThat(saved.getEvent()).isSameAs(event);
		assertThat(saved.getFan()).isSameAs(fan);
		assertThat(saved.getEntryOrder()).isEqualTo(3);
		assertThat(saved.getAppliedAt()).isEqualTo(APPLIED_AT);
		assertThat(saved.getStatus()).isEqualTo(EventEntryStatus.APPLIED);
	}

	@DisplayName("이미 저장된 신청이면 다시 저장하지 않는다 (같은 메시지 중복 처리)")
	@Test
	void skipWhenAlreadySaved() {
		given(eventEntryRepository.existsByEventIdAndFanId(1L, 100L)).willReturn(true);

		service.saveEntry(COMMAND);

		verify(eventEntryRepository, never()).save(any());
	}

	@DisplayName("이벤트가 없으면 EVENT_NOT_FOUND 예외가 발생한다")
	@Test
	void throwWhenEventNotFound() {
		given(eventRepository.findById(1L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.saveEntry(COMMAND))
			.isInstanceOf(DomainException.class)
			.extracting(e -> ((DomainException) e).getErrorCode())
			.isEqualTo(ErrorCode.EVENT_NOT_FOUND);
		verify(eventEntryRepository, never()).save(any());
	}

	@DisplayName("팬이 없으면 FAN_NOT_FOUND 예외가 발생한다")
	@Test
	void throwWhenFanNotFound() {
		given(eventRepository.findById(1L)).willReturn(Optional.of(mock(Event.class)));
		given(fanRepository.findById(100L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.saveEntry(COMMAND))
			.isInstanceOf(DomainException.class)
			.extracting(e -> ((DomainException) e).getErrorCode())
			.isEqualTo(ErrorCode.FAN_NOT_FOUND);
		verify(eventEntryRepository, never()).save(any());
	}
}
