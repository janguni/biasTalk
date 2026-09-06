package com.example.biasTalk.interfaces.event;

import com.example.biasTalk.application.service.commandService.EventCommandService;
import com.example.biasTalk.application.service.queryService.CelebrityQueryService;
import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.interfaces.event.dto.EventRegisterReqDto;
import com.example.biasTalk.interfaces.event.mapper.EventCreateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/event")
public class EventRegisterController {

	private final EventCommandService service;
	private final EventCreateMapper mapper;
	private final CelebrityQueryService celebrityQueryService;

	/**
	 * 이벤트 생성
	 */
	@PostMapping
	public ResponseEntity<Void> register(
		@AuthenticationPrincipal User principal,
		@RequestBody EventRegisterReqDto requestDto) {

		Celebrity celebrity = celebrityQueryService.getCelebrity(principal);

		service.registerEvent(celebrity, mapper.toCommand(requestDto));
		return ResponseEntity.ok().build();
	}



}
