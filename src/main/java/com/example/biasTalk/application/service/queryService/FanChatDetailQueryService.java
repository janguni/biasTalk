package com.example.biasTalk.application.service.queryService;

import static com.example.biasTalk.domain.exception.ErrorCode.FAN_CHAT_NOT_FOUND;

import com.example.biasTalk.application.service.queryDto.FanChatDetailQueryResult;
import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import com.example.biasTalk.domain.fanchat.repository.FanChatInfoRepository;
import com.example.biasTalk.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class FanChatDetailQueryService {

	private final FanChatInfoRepository fanChatInfoRepository;

	public FanChatDetailQueryResult getFanChatDetail(Long fanChatId) {
		FanChatInfo fanChatInfo = fanChatInfoRepository.findById(fanChatId).orElseThrow(
			() -> new DomainException(FAN_CHAT_NOT_FOUND));
		return FanChatDetailQueryResult.of(fanChatInfo);
	}

}
