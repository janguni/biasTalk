package com.example.biasTalk.application.service.commandService;

import static com.example.biasTalk.domain.exception.ErrorCode.EVENT_ALREADY_EXISTS;

import com.example.biasTalk.application.service.commandDto.EventRegisterCommand;
import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.repository.EventRepository;
import com.example.biasTalk.domain.exception.DomainException;
import io.netty.util.internal.StringUtil;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class EventCommandService {
	private final EventRepository eventRepository;
	/**
	 * 이벤트 등록
	 */
	public void registerEvent(Celebrity celebrity, EventRegisterCommand command) {
		// 1. 시간 겹치는지 확인
		validOverLappedOtherEvents(command, celebrity);

		// 2. 이벤트 생성
		Event event = Event.createEvent(celebrity, command.eventName(), command.beginDateTime(), command.maxFanCount(), command.maxMinutePerFan());

		eventRepository.save(event);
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
