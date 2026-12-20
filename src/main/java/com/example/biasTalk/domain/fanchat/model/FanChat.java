package com.example.biasTalk.domain.fanchat.model;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.enums.FanChatStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "fan_chat")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class FanChat {

    private static final int MAX_FAN_CHAT_NAME_LENGTH = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "celebrity_id", nullable = false)
    private Celebrity celebrity;

    @Column(nullable = false, length = MAX_FAN_CHAT_NAME_LENGTH)
    private String fanChatName;

    @Audited
    private FanChatPeriod fanChatPeriod;

    @Column(name = "max_fans", nullable = false)
    private Integer maxFanCount;

    @Audited
    @Column(name = "max_time", nullable = false)
    private Integer maxMinutePerFan; // 1명 당 최대 대화 시간(분)

    @Audited
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 1)
    private FanChatStatus status;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime regDate;

    @LastModifiedDate
    private LocalDateTime modDate;

    private FanChat(Celebrity celebrity, String fanChatName, FanChatPeriod fanChatPeriod, FanChatStatus status, Integer maxFanCount, Integer maxMinutePerFan) {
        if (celebrity == null) {
            throw new IllegalArgumentException("셀럽이 없습니다.");
        }
        if (fanChatName == null || fanChatName.isBlank()) {
            throw new IllegalArgumentException("팬 채팅 명이 없습니다.");
        }
        if (fanChatName.length() > MAX_FAN_CHAT_NAME_LENGTH) {
            throw new IllegalArgumentException("팬 채팅 명은 " + MAX_FAN_CHAT_NAME_LENGTH + "자 이하여야 합니다: " + fanChatName.length());
        }
        if (fanChatPeriod == null || fanChatPeriod.getBeginDateTime() == null || fanChatPeriod.getEndDateTime() == null) {
            throw new IllegalArgumentException("팬 채팅 기간이 없습니다.");
        }
        if (!fanChatPeriod.getEndDateTime().isAfter(fanChatPeriod.getBeginDateTime())) {
            throw new IllegalArgumentException("팬 채팅 종료 일시는 시작 일시 이후여야 합니다.");
        }
        if (status == null) {
            throw new IllegalArgumentException("팬 채팅 상태가 없습니다.");
        }
        if (maxFanCount == null || maxFanCount <= 0) {
            throw new IllegalArgumentException("최대 참여 가능 팬 수가 올바르지 않습니다: " + maxFanCount);
        }
        if (maxMinutePerFan == null || maxMinutePerFan <= 0) {
            throw new IllegalArgumentException("팬 당 최대 대화 시간이 올바르지 않습니다: " + maxMinutePerFan);
        }

        this.celebrity = celebrity;
        this.fanChatName = fanChatName;
        this.fanChatPeriod = fanChatPeriod;
        this.status = status;
        this.maxFanCount = maxFanCount;
        this.maxMinutePerFan = maxMinutePerFan;
    }

    /**
     * 팬 채팅 신규 등록
     * @param celebrity 셀럽
     * @param fanChatName 팬 채팅 이름
     * @param fanChatStartTime 팬 채팅 시작일시
     * @param maxFanCount 최대 팬 수
     * @param maxMinutePerFan 팬 당 최대 대화 시간
     * @return 등록할 팬 채팅
     */
    public static FanChat createFanChat(Celebrity celebrity, String fanChatName, LocalDateTime fanChatStartTime, Integer maxFanCount, Integer maxMinutePerFan) {

        return new FanChat(
            celebrity,
            fanChatName,
            new FanChatPeriod(fanChatStartTime, getFanChatEndTime(fanChatStartTime, maxFanCount, maxMinutePerFan)),
            FanChatStatus.R,
            maxFanCount,
            maxMinutePerFan
        );
    }

    public static LocalDateTime getFanChatEndTime(LocalDateTime fanChatStartTime, int maxFanCount, int maxMinutePerFan) {
        return fanChatStartTime.plusMinutes((long) maxFanCount * maxMinutePerFan);
    }
}
