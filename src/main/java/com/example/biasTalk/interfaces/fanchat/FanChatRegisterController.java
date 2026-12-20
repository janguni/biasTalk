package com.example.biasTalk.interfaces.fanchat;

import com.example.biasTalk.application.service.commandService.FanChatCommandService;
import com.example.biasTalk.application.service.queryService.CelebrityQueryService;
import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.interfaces.fanchat.dto.FanChatRegisterReqDto;
import com.example.biasTalk.interfaces.fanchat.mapper.FanChatCreateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/fan-chats")
public class FanChatRegisterController {

	private final FanChatCommandService service;
	private final FanChatCreateMapper mapper;
	private final CelebrityQueryService celebrityQueryService;

	/**
	 * 팬 채팅 생성
	 */
	@PostMapping
	public ResponseEntity<Void> register(@RequestBody FanChatRegisterReqDto requestDto) {

		Celebrity celebrity = celebrityQueryService.getCelebrity(requestDto.celebrityId());

		service.registerFanChat(celebrity, mapper.toCommand(requestDto));
		return ResponseEntity.ok().build();
	}



}
