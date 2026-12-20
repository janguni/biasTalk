package com.example.biasTalk.application.service.commandService;

import static com.example.biasTalk.domain.exception.ErrorCode.EVENT_NOT_FOUND;

import com.example.biasTalk.application.service.commandDto.EventEntrySaveCommand;
import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.model.EventEntry;
import com.example.biasTalk.domain.event.repository.EventEntryRepository;
import com.example.biasTalk.domain.event.repository.EventRepository;
import com.example.biasTalk.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 이벤트 신청 내역 저장 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventEntrySaveCommandService {

	private final EventEntryRepository eventEntryRepository;
	private final EventRepository eventRepository;

	/**
	 * 이벤트 신청 내역 저장
	 * <p>
	 * 	이미 저장된 이벤트 신청 내역인 경우 저장하지 않는다.
	 * </p>
	 * @param command 신청 내역 저장 커맨드
	 */
	@Transactional
	public void saveEntry(EventEntrySaveCommand command) {

		// 이미 저장된 경우 건너뛴다.
		if (eventEntryRepository.existsByEventIdAndEmail(command.eventId(), command.email())) {
			log.info("eventId={}, entryOrder={} 이미 저장된 신청 내역이므로 건너뛴다.", command.eventId(), command.entryOrder());
			return;
		}

		Event event = eventRepository.findById(command.eventId())
			.orElseThrow(() -> new DomainException(EVENT_NOT_FOUND));

		eventEntryRepository.save(new EventEntry(event, command.email(), command.nickname(), command.entryOrder(), command.appliedAt()));
	}
}
