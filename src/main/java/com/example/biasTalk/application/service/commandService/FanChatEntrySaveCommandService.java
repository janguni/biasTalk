package com.example.biasTalk.application.service.commandService;

import static com.example.biasTalk.domain.exception.ErrorCode.FAN_CHAT_NOT_FOUND;

import com.example.biasTalk.application.service.commandDto.FanChatEntrySaveCommand;
import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import com.example.biasTalk.domain.fanchat.model.FanChatEntry;
import com.example.biasTalk.domain.fanchat.repository.FanChatEntryRepository;
import com.example.biasTalk.domain.fanchat.repository.FanChatInfoRepository;
import com.example.biasTalk.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 팬 채팅 신청 내역 저장 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FanChatEntrySaveCommandService {

	private final FanChatEntryRepository fanChatEntryRepository;
	private final FanChatInfoRepository fanChatInfoRepository;

	/**
	 * 팬 채팅 신청 내역 저장
	 * <p>
	 * 	이미 저장된 팬 채팅 신청 내역인 경우 저장하지 않는다.
	 * </p>
	 * @param command 신청 내역 저장 커맨드
	 */
	@Transactional
	public void saveEntry(FanChatEntrySaveCommand command) {

		// 이미 저장된 경우 건너뛴다.
		if (fanChatEntryRepository.existsByFanChatIdAndEmail(command.fanChatId(), command.email())) {
			log.info("fanChatId={}, entryOrder={} 이미 저장된 신청 내역이므로 건너뛴다.", command.fanChatId(), command.entryOrder());
			return;
		}

		FanChatInfo fanChatInfo = fanChatInfoRepository.findById(command.fanChatId())
			.orElseThrow(() -> new DomainException(FAN_CHAT_NOT_FOUND));

		fanChatEntryRepository.save(new FanChatEntry(fanChatInfo, command.email(), command.nickname(), command.entryOrder(), command.appliedAt()));
	}
}
