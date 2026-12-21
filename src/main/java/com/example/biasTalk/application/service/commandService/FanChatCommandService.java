package com.example.biasTalk.application.service.commandService;

import static com.example.biasTalk.domain.exception.ErrorCode.FAN_CHAT_ALREADY_EXISTS;

import com.example.biasTalk.application.service.commandDto.FanChatRegisterCommand;
import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import com.example.biasTalk.domain.fanchat.repository.FanChatInfoRepository;
import com.example.biasTalk.domain.fanchat.repository.FanChatSeatRepository;
import com.example.biasTalk.domain.exception.DomainException;
import io.netty.util.internal.StringUtil;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Slf4j
@RequiredArgsConstructor
public class FanChatCommandService {
	private final FanChatInfoRepository fanChatInfoRepository;
	private final FanChatSeatRepository fanChatSeatRepository;
	private final EntryCodeGenerator entryCodeGenerator;
	private final PasswordEncoder passwordEncoder;

	/**
	 * 팬 채팅 등록
	 */
	@Transactional
	public void registerFanChat(Celebrity celebrity, FanChatRegisterCommand command) {
		// 1. 팬 채팅 생성 (등록 조건 검사)
		String celebrityEntryCode = entryCodeGenerator.generate();
		FanChatInfo fanChatInfo = FanChatInfo.createFanChatInfo(celebrity, command.adminId(), command.fanChatName(), command.beginDateTime(), command.maxFanCount(), command.maxMinutePerFan(), passwordEncoder.encode(celebrityEntryCode));

		// 2. 시간 겹치는지 확인
		validOverLappedOtherFanChats(command, celebrity);

		fanChatInfo = fanChatInfoRepository.save(fanChatInfo);

		// 3. 선착순 좌석 오픈
		fanChatSeatRepository.open(fanChatInfo.getId(), fanChatInfo.getMaxFanCount());

		// 4. DB 커밋 실패 시 좌석 제거 (보상 처리)
		removeSeatsOnRollback(fanChatInfo.getId());
	}

	/**
	 * 트랜잭션이 커밋되지 않으면 오픈한 좌석 제거
	 * @param fanChatId 팬 채팅 ID
	 */
	private void removeSeatsOnRollback(long fanChatId) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				if (status == STATUS_COMMITTED) {
					return;
				}
				try {
					fanChatSeatRepository.remove(fanChatId);
					log.warn("fanChatId={} DB 롤백으로 좌석 제거", fanChatId);
				} catch (Exception e) {
					log.error("fanChatId={} 좌석 제거 실패 (TTL 만료 시 자동 제거됨)", fanChatId, e);
				}
			}
		});
	}

	/**
	 * 팬 채팅 시간 중복 확인
	 * @param command 팬 채팅 생성 command
	 * @param celebrity 연예인
	 */
	private void validOverLappedOtherFanChats(FanChatRegisterCommand command, Celebrity celebrity) {
		List<FanChatInfo> sameDateFanChats = fanChatInfoRepository.findByCelebrityIdAndDate(celebrity,
			command.beginDateTime(), command.beginDateTime().plusMinutes((long) command.maxFanCount() * command.maxMinutePerFan()));

		if (!sameDateFanChats.isEmpty()) {
			throw new DomainException(FAN_CHAT_ALREADY_EXISTS, getFanChatNames(sameDateFanChats));
		}
	}

    /**
     * 팬 채팅 목록 이름 추출
     * @param fanChats 이름 추출할 팬 채팅 목록
     * @return ,로 구분된 팬 채팅 목록 이름
     */
    private String getFanChatNames(List<FanChatInfo> fanChats) {
        return fanChats.stream()
            .map(FanChatInfo::getFanChatName)
            .filter(name -> !StringUtil.isNullOrEmpty(name))
            .collect(Collectors.joining(", "));
    }
}
