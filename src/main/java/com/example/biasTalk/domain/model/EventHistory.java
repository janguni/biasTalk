package com.example.biasTalk.domain.model;

import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.enums.EventStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class EventHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 1)
    private EventStatus status; // 변경된 당시의 상태

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdDate; // 이력이 기록된 시간

    public EventHistory(Event event) {
        this.event = event;
        this.status = event.getStatus();
    }
}
