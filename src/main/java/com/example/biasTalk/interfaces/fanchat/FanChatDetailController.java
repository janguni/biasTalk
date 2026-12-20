package com.example.biasTalk.interfaces.fanchat;

import com.example.biasTalk.application.service.queryDto.FanChatDetailQueryResult;
import com.example.biasTalk.application.service.queryService.FanChatDetailQueryService;
import com.example.biasTalk.interfaces.fanchat.dto.FanChatDetailRspDto;
import com.example.biasTalk.interfaces.fanchat.mapper.FanChatDetailMapper;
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
@RequestMapping("/fan-chats")
public class FanChatDetailController {

	private final FanChatDetailQueryService fanChatDetailQueryService;
	private final FanChatDetailMapper detailMapper;

	/**
	 * 팬 채팅 상세 조회
	 */
	@GetMapping("/{fanChatId}")
	public ResponseEntity<FanChatDetailRspDto> getFanChatDetail(@PathVariable Long fanChatId) {
		log.info("팬 채팅 조회 들어옴!");
		FanChatDetailQueryResult queryResult = fanChatDetailQueryService.getFanChatDetail(fanChatId);
		FanChatDetailRspDto rspDto = detailMapper.toRspDto(queryResult);
		return ResponseEntity.ok().body(rspDto);
	}

}
