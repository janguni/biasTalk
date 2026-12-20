package com.example.biasTalk.application.service.commandService;

import static com.example.biasTalk.domain.exception.ErrorCode.ALREADY_APPLIED_ENTRY;
import static com.example.biasTalk.domain.exception.ErrorCode.FAN_CHAT_ENTRY_FULL;
import static com.example.biasTalk.domain.exception.ErrorCode.FAN_CHAT_NOT_FOUND;

import com.example.biasTalk.application.service.commandDto.FanChatEntryCommand;
import com.example.biasTalk.domain.fanchat.model.SeatReservation;
import com.example.biasTalk.domain.fanchat.repository.FanChatSeatRepository;
import com.example.biasTalk.domain.exception.DomainException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 팬 채팅 입장 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FanChatEntryCommandService {

	private final FanChatSeatRepository fanChatSeatRepository;

	/**
	 * 팬 채팅 신청
	 * <p>좌석 선점과 신청 내역 저장 요청 접수까지만 처리하고 바로 반환한다.</p>
	 * <p>신청 내역의 DB 저장은 비동기로 처리된다. (FanChatEntrySaveCommandService)</p>
	 * @param command 팬 채팅 신청 커맨드
	 * @return 입장 순서
	 */
	public int applyFanChatEntry(FanChatEntryCommand command) {
		long fanChatId = command.fanChatId();
		LocalDateTime appliedAt = LocalDateTime.now();

		SeatReservation reservation = fanChatSeatRepository.reserveAndSubmit(fanChatId, command.email(), command.nickname(), appliedAt);

		switch (reservation.result()) {
			case RESERVED -> log.debug("fanChatId={} 신청 접수 (입장 순서={})", fanChatId, reservation.entryOrder());
			case ALREADY_RESERVED -> throw new DomainException(ALREADY_APPLIED_ENTRY);
			case SOLD_OUT -> throw new DomainException(FAN_CHAT_ENTRY_FULL);
			case FAN_CHAT_NOT_FOUND -> throw new DomainException(FAN_CHAT_NOT_FOUND);
		}

		return reservation.entryOrder();
	}
}
