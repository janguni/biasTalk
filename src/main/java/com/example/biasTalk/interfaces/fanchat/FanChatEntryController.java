package com.example.biasTalk.interfaces.fanchat;

import com.example.biasTalk.application.service.commandDto.FanChatEntryCommand;
import com.example.biasTalk.application.service.commandService.FanChatEntryCommandService;
import com.example.biasTalk.interfaces.fanchat.dto.FanChatEntryReqDto;
import com.example.biasTalk.interfaces.fanchat.dto.FanChatEntryRspDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/fan-chats")
public class FanChatEntryController {

	private final FanChatEntryCommandService fanChatEntryCommandService;

	/**
	 * 팬 채팅 선착순 신청
	 * <p>좌석 선점까지만 처리하고 바로 입장 순서를 응답한다. (신청 내역 DB 저장은 비동기)</p>
	 * @param fanChatId 팬 채팅 ID
	 * @param requestDto 신청하는 팬 정보
	 * @return 입장 순서
	 */
	@PostMapping("/{fanChatId}/entry")
	public ResponseEntity<FanChatEntryRspDto> applyEntry(
		@PathVariable Long fanChatId,
		@RequestBody FanChatEntryReqDto requestDto) {
		// 신청 (선착순 요청이 몰리므로 DB를 조회하지 않음)
		int entryOrder = fanChatEntryCommandService.applyFanChatEntry(
			new FanChatEntryCommand(fanChatId, requestDto.email(), requestDto.nickname()));

		return ResponseEntity.ok(new FanChatEntryRspDto(entryOrder));
	}
}
