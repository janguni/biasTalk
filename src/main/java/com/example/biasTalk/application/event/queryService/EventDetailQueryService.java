package com.example.biasTalk.application.event.queryService;

import static com.example.biasTalk.domain.exception.ErrorCode.EVENT_NOT_FOUND;

import com.example.biasTalk.application.event.queryDto.EventDetailQueryResult;
import com.example.biasTalk.domain.celebrity.repository.CelebrityRepository;
import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.repository.EventRepository;
import com.example.biasTalk.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventDetailQueryService {

	private final EventRepository eventRepository;

	public EventDetailQueryResult getEventDetail(Long eventId) {
		Event event = eventRepository.findById(eventId).orElseThrow(
			() -> new DomainException(EVENT_NOT_FOUND));
		return EventDetailQueryResult.of(event);
	}

}
