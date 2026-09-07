package com.example.biasTalk.interfaces.event;

import com.example.biasTalk.application.service.queryDto.EventDetailQueryResult;
import com.example.biasTalk.application.service.queryService.EventDetailQueryService;
import com.example.biasTalk.interfaces.event.dto.EventDetailRspDto;
import com.example.biasTalk.interfaces.event.mapper.EventDetailMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/event")
public class EventDetailController {

	private final EventDetailQueryService eventDetailQueryService;
	private final EventDetailMapper detailMapper;

	/**
	 * 이벤트 상세 조회
	 */
	@GetMapping("/{eventId}")
	public ResponseEntity<EventDetailRspDto> getEventDetail(@PathVariable Long eventId) {
		log.info("이벤트 조회 들어옴!");
		EventDetailQueryResult queryResult = eventDetailQueryService.getEventDetail(eventId);
		EventDetailRspDto rspDto = detailMapper.toRspDto(queryResult);
		return ResponseEntity.ok().body(rspDto);
	}

}
