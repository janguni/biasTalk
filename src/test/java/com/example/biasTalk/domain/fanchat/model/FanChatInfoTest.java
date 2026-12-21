package com.example.biasTalk.domain.fanchat.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.testData.CelebrityTestData;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FanChatInfoTest {

	private static final Long ADMIN_ID = 1L;
	private static final String ENTRY_CODE = "hashed-code";
	private static final LocalDateTime BEGIN = LocalDateTime.now().plusDays(1);

	@Test
	@DisplayName("등록 조건에 맞으면 팬 채팅을 만들 수 있다")
	void createFanChatInfo() {
		FanChatInfo fanChatInfo = create(BEGIN, 10, 3);

		assertThat(fanChatInfo.getBeginDateTime()).isEqualTo(BEGIN);
	}

	@Test
	@DisplayName("시작 일시가 없으면 팬 채팅을 만들 수 없다")
	void createWithoutBeginDateTime() {
		assertThatThrownBy(() -> create(null, 10, 3))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("팬 채팅 시작 일시가 없습니다.");
	}

	@Test
	@DisplayName("등록자에 관리자 ID를, 셀럽 입장 코드에 받은 값을 저장한다")
	void createWithRegisterAndEntryCode() {
		FanChatInfo fanChatInfo = create(BEGIN, 10, 3);

		assertThat(fanChatInfo.getRegister()).isEqualTo(ADMIN_ID);
		assertThat(fanChatInfo.getCelebrityEntryCode()).isEqualTo(ENTRY_CODE);
	}

	@Test
	@DisplayName("셀럽 입장 코드가 없으면 팬 채팅을 만들 수 없다")
	void createWithoutEntryCode() {
		assertThatThrownBy(() -> FanChatInfo.createFanChatInfo(CelebrityTestData.getCelebrity(1L), ADMIN_ID, "대화", BEGIN, 10, 3, " "))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("셀럽 입장 코드가 없습니다.");
	}

	@Test
	@DisplayName("관리자 ID가 없으면 팬 채팅을 만들 수 없다")
	void createWithoutAdminId() {
		assertThatThrownBy(() -> FanChatInfo.createFanChatInfo(CelebrityTestData.getCelebrity(1L), null, "대화", BEGIN, 10, 3, ENTRY_CODE))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("관리자 ID가 없습니다.");
	}

	@ParameterizedTest
	@ValueSource(ints = {1, 100})
	@DisplayName("정원은 1명부터 100명까지 가능하다")
	void createWithValidFanCount(int maxFanCount) {
		assertThat(create(BEGIN, maxFanCount, 3).getMaxFanCount()).isEqualTo(maxFanCount);
	}

	@ParameterizedTest
	@ValueSource(ints = {0, 101})
	@DisplayName("정원이 1~100명을 벗어나면 팬 채팅을 만들 수 없다")
	void createWithInvalidFanCount(int maxFanCount) {
		assertThatThrownBy(() -> create(BEGIN, maxFanCount, 3))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageStartingWith("정원은");
	}

	@ParameterizedTest
	@ValueSource(ints = {1, 60})
	@DisplayName("대화 시간은 1분부터 60분까지 가능하다")
	void createWithValidMinutePerFan(int maxMinutePerFan) {
		assertThat(create(BEGIN, 10, maxMinutePerFan).getMaxMinutePerFan()).isEqualTo(maxMinutePerFan);
	}

	@ParameterizedTest
	@ValueSource(ints = {0, 61})
	@DisplayName("대화 시간이 1~60분을 벗어나면 팬 채팅을 만들 수 없다")
	void createWithInvalidMinutePerFan(int maxMinutePerFan) {
		assertThatThrownBy(() -> create(BEGIN, 10, maxMinutePerFan))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageStartingWith("팬 당 대화 시간은");
	}

	@Test
	@DisplayName("시작 일시가 등록 시각으로부터 10분보다 뒤면 만들 수 있다")
	void createWithBeginMoreThanTenMinutesLater() {
		LocalDateTime beginDateTime = LocalDateTime.now().plusMinutes(11);

		assertThat(create(beginDateTime, 10, 3).getBeginDateTime()).isEqualTo(beginDateTime);
	}

	@Test
	@DisplayName("시작 일시가 등록 시각으로부터 10분보다 빠르면 만들 수 없다")
	void createWithTooEarlyBegin() {
		assertThatThrownBy(() -> create(LocalDateTime.now().plusMinutes(9), 10, 3))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageStartingWith("팬 채팅 시작 일시는");
	}

	private static FanChatInfo create(LocalDateTime beginDateTime, int maxFanCount, int maxMinutePerFan) {
		return FanChatInfo.createFanChatInfo(CelebrityTestData.getCelebrity(1L), ADMIN_ID, "대화", beginDateTime, maxFanCount, maxMinutePerFan, ENTRY_CODE);
	}
}
