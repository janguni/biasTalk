package com.example.biasTalk.application.service.queryService;

import com.example.biasTalk.domain.exception.DomainException;
import com.example.biasTalk.domain.exception.ErrorCode;
import com.example.biasTalk.domain.fan.model.Fan;
import com.example.biasTalk.domain.fan.repository.FanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OAuthFanQueryService {

	private final FanRepository fanRepository;

	/**
	 * principal을 통해 팬 엔티티를 조회한다.
	 * @param principal
	 * @return fan entity
	 * @throws DomainException principal null
	 * @throws DomainException 팬 조회 실패
	 */
	public Fan getFan(User principal) {
		if (principal == null) {
			throw new DomainException(ErrorCode.INVALID_INPUT_VALUE);
		}
		return fanRepository.findById(Long.parseLong(principal.getUsername()))
			.orElseThrow(() -> new DomainException(ErrorCode.FAN_NOT_FOUND));
	}

	/**
	 * principal에서 팬 ID만 꺼낸다. (DB 조회 X)
	 * <p>JWT subject에 팬 ID가 들어 있으므로, 팬 엔티티가 필요 없는 경우(선착순 신청 등) DB 부하 없이 사용한다.</p>
	 * <p>팬이 실제로 존재하는지는 확인하지 않는다.</p>
	 * @param principal
	 * @return 팬 ID
	 * @throws DomainException principal null
	 */
	public long getFanId(User principal) {
		if (principal == null) {
			throw new DomainException(ErrorCode.INVALID_INPUT_VALUE);
		}
		return Long.parseLong(principal.getUsername());
	}
}
