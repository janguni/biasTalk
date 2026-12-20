package com.example.biasTalk.domain.event.model;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.enums.EventStatus;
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
@Table(name = "events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Event {

    private static final int MAX_EVENT_NAME_LENGTH = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "celebrity_id", nullable = false)
    private Celebrity celebrity;

    @Column(nullable = false, length = MAX_EVENT_NAME_LENGTH)
    private String eventName;

    @Audited
    private EventPeriod eventPeriod;

    @Column(name = "max_fans", nullable = false)
    private Integer maxFanCount;

    @Audited
    @Column(name = "max_time", nullable = false)
    private Integer maxMinutePerFan; // 1명 당 최대 대화 시간(분)

    @Audited
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 1)
    private EventStatus status;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime regDate;

    @LastModifiedDate
    private LocalDateTime modDate;

    private Event(Celebrity celebrity, String eventName, EventPeriod eventPeriod, EventStatus status, Integer maxFanCount, Integer maxMinutePerFan) {
        if (celebrity == null) {
            throw new IllegalArgumentException("셀럽이 없습니다.");
        }
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException("이벤트 명이 없습니다.");
        }
        if (eventName.length() > MAX_EVENT_NAME_LENGTH) {
            throw new IllegalArgumentException("이벤트 명은 " + MAX_EVENT_NAME_LENGTH + "자 이하여야 합니다: " + eventName.length());
        }
        if (eventPeriod == null || eventPeriod.getBeginDateTime() == null || eventPeriod.getEndDateTime() == null) {
            throw new IllegalArgumentException("이벤트 기간이 없습니다.");
        }
        if (!eventPeriod.getEndDateTime().isAfter(eventPeriod.getBeginDateTime())) {
            throw new IllegalArgumentException("이벤트 종료 일시는 시작 일시 이후여야 합니다.");
        }
        if (status == null) {
            throw new IllegalArgumentException("이벤트 상태가 없습니다.");
        }
        if (maxFanCount == null || maxFanCount <= 0) {
            throw new IllegalArgumentException("최대 참여 가능 팬 수가 올바르지 않습니다: " + maxFanCount);
        }
        if (maxMinutePerFan == null || maxMinutePerFan <= 0) {
            throw new IllegalArgumentException("팬 당 최대 대화 시간이 올바르지 않습니다: " + maxMinutePerFan);
        }

        this.celebrity = celebrity;
        this.eventName = eventName;
        this.eventPeriod = eventPeriod;
        this.status = status;
        this.maxFanCount = maxFanCount;
        this.maxMinutePerFan = maxMinutePerFan;
    }

    /**
     * 이벤트 신규 등록
     * @param celebrity 셀럽
     * @param eventName 이벤트 이름
     * @param eventStartTime 이벤트 시작일시
     * @param maxFanCount 최대 팬 수
     * @param maxMinutePerFan 팬 당 최대 대화 시간
     * @return 등록할 이벤트
     */
    public static Event createEvent(Celebrity celebrity, String eventName, LocalDateTime eventStartTime, Integer maxFanCount, Integer maxMinutePerFan) {

        return new Event(
            celebrity,
            eventName,
            new EventPeriod(eventStartTime, getEventEndTime(eventStartTime, maxFanCount, maxMinutePerFan)),
            EventStatus.R,
            maxFanCount,
            maxMinutePerFan
        );
    }

    public static LocalDateTime getEventEndTime(LocalDateTime eventStartTime, int maxFanCount, int maxMinutePerFan) {
        return eventStartTime.plusMinutes((long) maxFanCount * maxMinutePerFan);
    }
}
