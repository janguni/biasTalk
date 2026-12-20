package com.example.biasTalk.application.service.commandService;

import static com.example.biasTalk.domain.exception.ErrorCode.ALREADY_APPLIED_ENTRY;
import static com.example.biasTalk.domain.exception.ErrorCode.EVENT_ENTRY_FULL;
import static com.example.biasTalk.domain.exception.ErrorCode.EVENT_NOT_FOUND;

import com.example.biasTalk.application.service.commandDto.EventEntryCommand;
import com.example.biasTalk.domain.event.model.SeatReservation;
import com.example.biasTalk.domain.event.repository.EventSeatRepository;
import com.example.biasTalk.domain.exception.DomainException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 이벤트 입장 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventEntryCommandService {

	private final EventSeatRepository eventSeatRepository;

	/**
	 * 이벤트 신청
	 * <p>좌석 선점과 신청 내역 저장 요청 접수까지만 처리하고 바로 반환한다.</p>
	 * <p>신청 내역의 DB 저장은 비동기로 처리된다. (EventEntrySaveCommandService)</p>
	 * @param command 이벤트 신청 커맨드
	 * @return 입장 순서
	 */
	public int applyEventEntry(EventEntryCommand command) {
		long eventId = command.eventId();
		long fanId = command.fanId();
		LocalDateTime appliedAt = LocalDateTime.now();

		SeatReservation reservation = eventSeatRepository.reserveAndSubmit(eventId, fanId, appliedAt);

		switch (reservation.result()) {
			case RESERVED -> log.debug("eventId={}, fanId={} 신청 접수 (입장 순서={})", eventId, fanId, reservation.entryOrder());
			case ALREADY_RESERVED -> throw new DomainException(ALREADY_APPLIED_ENTRY);
			case SOLD_OUT -> throw new DomainException(EVENT_ENTRY_FULL);
			case EVENT_NOT_FOUND -> throw new DomainException(EVENT_NOT_FOUND);
		}

		return reservation.entryOrder();
	}
}
