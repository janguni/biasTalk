package com.example.biasTalk.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.biasTalk.application.service.commandDto.FanChatEntrySaveCommand;
import com.example.biasTalk.application.service.commandService.FanChatEntrySaveCommandService;
import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import com.example.biasTalk.domain.fanchat.model.FanChatEntry;
import com.example.biasTalk.domain.fanchat.repository.FanChatEntryRepository;
import com.example.biasTalk.domain.fanchat.repository.FanChatInfoRepository;
import com.example.biasTalk.domain.exception.DomainException;
import com.example.biasTalk.domain.exception.ErrorCode;
import com.example.biasTalk.enums.FanChatEntryStatus;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class FanChatEntrySaveCommandServiceTest {

	private static final LocalDateTime APPLIED_AT = LocalDateTime.of(2026, 11, 23, 12, 0);
	private static final String EMAIL = "fan@example.com";
	private static final FanChatEntrySaveCommand COMMAND = new FanChatEntrySaveCommand(1L, EMAIL, "팬", 3, APPLIED_AT);

	private FanChatEntryRepository fanChatEntryRepository;
	private FanChatInfoRepository fanChatInfoRepository;
	private FanChatEntrySaveCommandService service;

	@BeforeEach
	void setUp() {
		fanChatEntryRepository = mock(FanChatEntryRepository.class);
		fanChatInfoRepository = mock(FanChatInfoRepository.class);
		service = new FanChatEntrySaveCommandService(fanChatEntryRepository, fanChatInfoRepository);
	}

	@DisplayName("메시지 내용대로 신청 내역을 저장한다")
	@Test
	void saveEntry() {
		FanChatInfo fanChatInfo = mock(FanChatInfo.class);
		given(fanChatEntryRepository.existsByFanChatIdAndEmail(1L, EMAIL)).willReturn(false);
		given(fanChatInfoRepository.findById(1L)).willReturn(Optional.of(fanChatInfo));

		service.saveEntry(COMMAND);

		ArgumentCaptor<FanChatEntry> captor = ArgumentCaptor.forClass(FanChatEntry.class);
		verify(fanChatEntryRepository).save(captor.capture());
		FanChatEntry saved = captor.getValue();
		assertThat(saved.getFanChatInfo()).isSameAs(fanChatInfo);
		assertThat(saved.getEmail()).isEqualTo(EMAIL);
		assertThat(saved.getNickname()).isEqualTo("팬");
		assertThat(saved.getEntryOrder()).isEqualTo(3);
		assertThat(saved.getAppliedAt()).isEqualTo(APPLIED_AT);
		assertThat(saved.getStatus()).isEqualTo(FanChatEntryStatus.APPLIED);
	}

	@DisplayName("이미 저장된 신청이면 다시 저장하지 않는다 (같은 메시지 중복 처리)")
	@Test
	void skipWhenAlreadySaved() {
		given(fanChatEntryRepository.existsByFanChatIdAndEmail(1L, EMAIL)).willReturn(true);

		service.saveEntry(COMMAND);

		verify(fanChatEntryRepository, never()).save(any());
	}

	@DisplayName("팬 채팅이 없으면 FAN_CHAT_NOT_FOUND 예외가 발생한다")
	@Test
	void throwWhenFanChatNotFound() {
		given(fanChatInfoRepository.findById(1L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.saveEntry(COMMAND))
			.isInstanceOf(DomainException.class)
			.extracting(e -> ((DomainException) e).getErrorCode())
			.isEqualTo(ErrorCode.FAN_CHAT_NOT_FOUND);
		verify(fanChatEntryRepository, never()).save(any());
	}
}
