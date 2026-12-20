package com.example.biasTalk.domain.fanchat.repository;

import com.example.biasTalk.domain.fanchat.model.SeatReservation;
import java.time.LocalDateTime;

/**
 * 팬 채팅 선착순 좌석 저장소
 */
public interface FanChatSeatRepository {

	/**
	 * 팬 채팅 좌석 오픈
	 * @param fanChatId 팬 채팅 ID
	 * @param capacity 좌석 수
	 */
	void open(long fanChatId, int capacity);

	/**
	 * 팬 채팅 좌석 제거
	 * @param fanChatId 팬 채팅 ID
	 */
	void remove(long fanChatId);

	/**
	 * 좌석 선점 + 신청 내역 저장 요청 접수
	 * <p>중복 확인, 마감 확인, 잔여석 차감, 입장 순서 부여를 원자적으로 수행한다.</p>
	 * <p>선점에 성공하면 신청 내역이 비동기 저장 큐에 함께 적재된다. (선점만 되고 적재가 누락되는 경우 없음)</p>
	 * @param fanChatId 팬 채팅 ID
	 * @param email 이메일 (중복 확인 기준)
	 * @param nickname 닉네임
	 * @param appliedAt 신청 일시
	 * @return 선점 결과 (성공 시 입장 순서 포함)
	 */
	SeatReservation reserveAndSubmit(long fanChatId, String email, String nickname, LocalDateTime appliedAt);
}
