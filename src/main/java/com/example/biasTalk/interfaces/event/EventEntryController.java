package com.example.biasTalk.interfaces.event;

import com.example.biasTalk.application.service.commandDto.EventEntryCommand;
import com.example.biasTalk.application.service.commandService.EventEntryCommandService;
import com.example.biasTalk.interfaces.event.dto.EventEntryReqDto;
import com.example.biasTalk.interfaces.event.dto.EventEntryRspDto;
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
@RequestMapping("/event")
public class EventEntryController {

	private final EventEntryCommandService eventEntryCommandService;

	/**
	 * 이벤트 선착순 신청
	 * <p>좌석 선점까지만 처리하고 바로 입장 순서를 응답한다. (신청 내역 DB 저장은 비동기)</p>
	 * @param eventId 이벤트 ID
	 * @param requestDto 신청하는 팬 정보
	 * @return 입장 순서
	 */
	@PostMapping("/{eventId}/entry")
	public ResponseEntity<EventEntryRspDto> applyEntry(
		@PathVariable Long eventId,
		@RequestBody EventEntryReqDto requestDto) {
		// 신청 (선착순 요청이 몰리므로 DB를 조회하지 않음)
		int entryOrder = eventEntryCommandService.applyEventEntry(
			new EventEntryCommand(eventId, requestDto.email(), requestDto.nickname()));

		return ResponseEntity.ok(new EventEntryRspDto(entryOrder));
	}
}
