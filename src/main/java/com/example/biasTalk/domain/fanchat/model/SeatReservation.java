package com.example.biasTalk.domain.fanchat.model;

/**
 * 선착순 좌석 선점 결과
 * @param result 선점 결과
 * @param entryOrder 입장 순서 (선점 성공 시에만 1 이상, 실패 시 0)
 */
public record SeatReservation(SeatReservationResult result, int entryOrder) {

	public static SeatReservation reserved(int entryOrder) {
		return new SeatReservation(SeatReservationResult.RESERVED, entryOrder);
	}

	public static SeatReservation failed(SeatReservationResult result) {
		return new SeatReservation(result, 0);
	}
}
