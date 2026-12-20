package com.example.biasTalk.application.service.commandService;

import static com.example.biasTalk.domain.exception.ErrorCode.EVENT_ALREADY_EXISTS;

import com.example.biasTalk.application.service.commandDto.EventRegisterCommand;
import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.repository.EventRepository;
import com.example.biasTalk.domain.event.repository.EventSeatRepository;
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
public class EventCommandService {
	private final EventRepository eventRepository;
	private final EventSeatRepository eventSeatRepository;
	/**
	 * 이벤트 등록
	 */
	@Transactional
	public void registerEvent(Celebrity celebrity, EventRegisterCommand command) {
		// 1. 시간 겹치는지 확인
		validOverLappedOtherEvents(command, celebrity);

		// 2. 이벤트 생성
		Event event = Event.createEvent(celebrity, command.eventName(), command.beginDateTime(), command.maxFanCount(), command.maxMinutePerFan());

		event = eventRepository.save(event);

		// 3. 선착순 좌석 오픈
		eventSeatRepository.open(event.getId(), event.getMaxFanCount());

		// 4. DB 커밋 실패 시 좌석 제거 (보상 처리)
		removeSeatsOnRollback(event.getId());
	}

	/**
	 * 트랜잭션이 커밋되지 않으면 오픈한 좌석 제거
	 * @param eventId 이벤트 ID
	 */
	private void removeSeatsOnRollback(long eventId) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				if (status == STATUS_COMMITTED) {
					return;
				}
				try {
					eventSeatRepository.remove(eventId);
					log.warn("eventId={} DB 롤백으로 좌석 제거", eventId);
				} catch (Exception e) {
					log.error("eventId={} 좌석 제거 실패 (TTL 만료 시 자동 제거됨)", eventId, e);
				}
			}
		});
	}

	/**
	 * 이벤트 시간 중복 확인
	 * @param command 이벤트 생성 command
	 * @param celebrity 연예인
	 */
	private void validOverLappedOtherEvents(EventRegisterCommand command, Celebrity celebrity) {
		List<Event> sameDateEvents = eventRepository.findByCelebrityIdAndDate(celebrity,
			command.beginDateTime(), Event.getEventEndTime(command.beginDateTime(), command.maxFanCount(), command.maxMinutePerFan()));

		if (!sameDateEvents.isEmpty()) {
			throw new DomainException(EVENT_ALREADY_EXISTS, getEventNames(sameDateEvents));
		}
	}

    /**
     * 이벤트 목록 이름 추출
     * @param events 이름 추출할 이벤트 목록
     * @return ,로 구분된 이벤트 목록 이름
     */
    private String getEventNames(List<Event> events) {
        return events.stream()
            .map(Event::getEventName)
            .filter(name -> !StringUtil.isNullOrEmpty(name))
            .collect(Collectors.joining(", "));
    }
}
