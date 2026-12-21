package com.example.biasTalk.domain.fanchat.model;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.enums.FanChatStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 팬 채팅 정보
 */
@Entity
@Table(name = "fan_chat_info")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class FanChatInfo {

    private static final int MAX_FAN_CHAT_NAME_LENGTH = 30; // 팬 채팅 이름 최대 글자 수
    private static final int MAX_FAN_COUNT_LIMIT = 100; // 정원 상한(명)
    private static final int MAX_MINUTE_PER_FAN_LIMIT = 60; // 1명 당 대화 시간 상한(분)
    private static final int MIN_MINUTES_BEFORE_BEGIN = 10; // 등록 후 시작까지 최소 시간(분)

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 식별자

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "celebrity_id", nullable = false)
    private Celebrity celebrity; // 팬 채팅을 진행하는 셀럽

    @Column(nullable = false, length = MAX_FAN_CHAT_NAME_LENGTH)
    private String fanChatName; // 팬 채팅 이름

    @Audited
    @Column(name = "begin_date_time", nullable = false)
    private LocalDateTime beginDateTime; // 채팅 시작 일시

    @Column(name = "max_fans", nullable = false)
    private Integer maxFanCount; // 정원

    @Audited
    @Column(name = "max_time", nullable = false)
    private Integer maxMinutePerFan; // 1명 당 최대 대화 시간(분)

    @Audited
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 1)
    private FanChatStatus status; // 팬 채팅 상태

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime regDateTime; // 등록 일시

    @LastModifiedDate
    private LocalDateTime editDateTime; // 수정 일시

    @Column(nullable = false, updatable = false)
    private Long register; // 등록자 (관리자 ID)

    // TODO: 팬 채팅 수정 기능을 만들 때 채운다
    @LastModifiedBy
    private String editor; // 수정자

    @Column(nullable = false)
    private String celebrityEntryCode; // 셀럽 입장 코드 (해시값. 원래 코드는 저장하지 않는다)

    private FanChatInfo(Celebrity celebrity, Long adminId, String fanChatName, LocalDateTime beginDateTime, FanChatStatus status, Integer maxFanCount, Integer maxMinutePerFan, String celebrityEntryCode) {
        if (celebrity == null) {
            throw new IllegalArgumentException("셀럽이 없습니다.");
        }
        if (adminId == null) {
            throw new IllegalArgumentException("관리자 ID가 없습니다.");
        }
        if (fanChatName == null || fanChatName.isBlank()) {
            throw new IllegalArgumentException("팬 채팅 명이 없습니다.");
        }
        if (fanChatName.length() > MAX_FAN_CHAT_NAME_LENGTH) {
            throw new IllegalArgumentException("팬 채팅 명은 " + MAX_FAN_CHAT_NAME_LENGTH + "자 이하여야 합니다: " + fanChatName.length());
        }
        if (beginDateTime == null) {
            throw new IllegalArgumentException("팬 채팅 시작 일시가 없습니다.");
        }
        if (status == null) {
            throw new IllegalArgumentException("팬 채팅 상태가 없습니다.");
        }
        if (maxFanCount == null || maxFanCount <= 0 || maxFanCount > MAX_FAN_COUNT_LIMIT) {
            throw new IllegalArgumentException("정원은 1명 이상 " + MAX_FAN_COUNT_LIMIT + "명 이하여야 합니다: " + maxFanCount);
        }
        if (maxMinutePerFan == null || maxMinutePerFan <= 0 || maxMinutePerFan > MAX_MINUTE_PER_FAN_LIMIT) {
            throw new IllegalArgumentException("팬 당 대화 시간은 1분 이상 " + MAX_MINUTE_PER_FAN_LIMIT + "분 이하여야 합니다: " + maxMinutePerFan);
        }
        if (celebrityEntryCode == null || celebrityEntryCode.isBlank()) {
            throw new IllegalArgumentException("셀럽 입장 코드가 없습니다.");
        }

        this.celebrity = celebrity;
        this.register = adminId;
        this.fanChatName = fanChatName;
        this.beginDateTime = beginDateTime;
        this.status = status;
        this.maxFanCount = maxFanCount;
        this.maxMinutePerFan = maxMinutePerFan;
        this.celebrityEntryCode = celebrityEntryCode;
    }

    /**
     * 팬 채팅 신규 등록
     * @param celebrity 셀럽
     * @param adminId 등록하는 관리자 ID
     * @param fanChatName 팬 채팅 이름
     * @param beginDateTime 팬 채팅 시작일시
     * @param maxFanCount 정원
     * @param maxMinutePerFan 팬 당 최대 대화 시간
     * @param celebrityEntryCode 해시한 셀럽 입장 코드
     * @return 등록할 팬 채팅
     */
    public static FanChatInfo createFanChatInfo(Celebrity celebrity, Long adminId, String fanChatName, LocalDateTime beginDateTime, Integer maxFanCount, Integer maxMinutePerFan, String celebrityEntryCode) {
        FanChatInfo fanChatInfo = new FanChatInfo(
            celebrity,
            adminId,
            fanChatName,
            beginDateTime,
            FanChatStatus.R,
            maxFanCount,
            maxMinutePerFan,
            celebrityEntryCode
        );
        if (beginDateTime.isBefore(LocalDateTime.now().plusMinutes(MIN_MINUTES_BEFORE_BEGIN))) {
            throw new IllegalArgumentException("팬 채팅 시작 일시는 등록 시각으로부터 최소 " + MIN_MINUTES_BEFORE_BEGIN + "분 뒤여야 합니다: " + beginDateTime);
        }
        return fanChatInfo;
    }
}
