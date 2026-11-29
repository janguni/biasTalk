package com.example.biasTalk.interfaces.event;

import com.example.biasTalk.application.service.commandDto.EventEntryCommand;
import com.example.biasTalk.application.service.commandService.EventEntryCommandService;
import com.example.biasTalk.application.service.queryService.OAuthFanQueryService;
import com.example.biasTalk.interfaces.event.dto.EventEntryRspDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/event")
public class EventEntryController {

	private final EventEntryCommandService eventEntryCommandService;
	private final OAuthFanQueryService oAuthFanQueryService;

	/**
	 * 이벤트 선착순 신청
	 * <p>좌석 선점까지만 처리하고 바로 입장 순서를 응답한다. (신청 내역 DB 저장은 비동기)</p>
	 * @param principal 로그인한 팬
	 * @param eventId 이벤트 ID
	 * @return 입장 순서
	 */
	@PostMapping("/{eventId}/entry")
	public ResponseEntity<EventEntryRspDto> applyEntry(
		@AuthenticationPrincipal User principal,
		@PathVariable Long eventId) {
		// 팬 ID (선착순 요청이 몰리므로 DB 조회 없이 JWT에서 꺼냄, 팬 존재 여부는 비동기 저장 시 확인)
		long fanId = oAuthFanQueryService.getFanId(principal);
	
		// 신청
		int entryOrder = eventEntryCommandService.applyEventEntry(new EventEntryCommand(eventId, fanId));

		return ResponseEntity.ok(new EventEntryRspDto(entryOrder));
	}
}
