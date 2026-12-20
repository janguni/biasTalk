package com.example.biasTalk.application.service.commandService;

import static com.example.biasTalk.domain.exception.ErrorCode.FAN_CHAT_ALREADY_EXISTS;

import com.example.biasTalk.application.service.commandDto.FanChatRegisterCommand;
import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChat;
import com.example.biasTalk.domain.fanchat.repository.FanChatRepository;
import com.example.biasTalk.domain.fanchat.repository.FanChatSeatRepository;
import com.example.biasTalk.domain.exception.DomainException;
import io.netty.util.internal.StringUtil;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Slf4j
@RequiredArgsConstructor
public class FanChatCommandService {
	private final FanChatRepository fanChatRepository;
	private final FanChatSeatRepository fanChatSeatRepository;
	/**
	 * 팬 채팅 등록
	 */
	@Transactional
	public void registerFanChat(Celebrity celebrity, FanChatRegisterCommand command) {
		// 1. 시간 겹치는지 확인
		validOverLappedOtherFanChats(command, celebrity);

		// 2. 팬 채팅 생성
		FanChat fanChat = FanChat.createFanChat(celebrity, command.fanChatName(), command.beginDateTime(), command.maxFanCount(), command.maxMinutePerFan());

		fanChat = fanChatRepository.save(fanChat);

		// 3. 선착순 좌석 오픈
		fanChatSeatRepository.open(fanChat.getId(), fanChat.getMaxFanCount());

		// 4. DB 커밋 실패 시 좌석 제거 (보상 처리)
		removeSeatsOnRollback(fanChat.getId());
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
		List<FanChat> sameDateFanChats = fanChatRepository.findByCelebrityIdAndDate(celebrity,
			command.beginDateTime(), FanChat.getFanChatEndTime(command.beginDateTime(), command.maxFanCount(), command.maxMinutePerFan()));

		if (!sameDateFanChats.isEmpty()) {
			throw new DomainException(FAN_CHAT_ALREADY_EXISTS, getFanChatNames(sameDateFanChats));
		}
	}

    /**
     * 팬 채팅 목록 이름 추출
     * @param fanChats 이름 추출할 팬 채팅 목록
     * @return ,로 구분된 팬 채팅 목록 이름
     */
    private String getFanChatNames(List<FanChat> fanChats) {
        return fanChats.stream()
            .map(FanChat::getFanChatName)
            .filter(name -> !StringUtil.isNullOrEmpty(name))
            .collect(Collectors.joining(", "));
    }
}
