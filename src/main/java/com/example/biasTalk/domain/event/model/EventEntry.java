package com.example.biasTalk.domain.event.model;

import com.example.biasTalk.domain.fan.model.Fan;
import com.example.biasTalk.enums.EventEntryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(
	name = "event_entry",
	uniqueConstraints = @UniqueConstraint(name = EventEntry.UK_EVENT_FAN, columnNames = {"event_id", "fan_id"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class EventEntry { // TODO: 주기적으로 삭제 ?

	/** 한 이벤트에 팬은 한 번만 신청 가능 (event_id + fan_id 유니크) */
	public static final String UK_EVENT_FAN = "uk_event_entry_event_fan";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "event_id", nullable = false)
	private Event event;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "fan_id", nullable = false)
	private Fan fan;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private EventEntryStatus status;

	@Column(name = "entry_order", nullable = false)
	private int entryOrder; // 입장 순서

	@Column(name = "applied_at", nullable = false)
	private LocalDateTime appliedAt; // 실제 신청 일시 (DB 저장 일시와 다를 수 있음)

	@CreatedDate
	@Column(updatable = false)
	private LocalDateTime regDate;

	@LastModifiedDate
	private LocalDateTime modDate;

	public EventEntry(Event event, Fan fan, int entryOrder, LocalDateTime appliedAt) {
		if (event == null) {
			throw new IllegalArgumentException("이벤트가 없습니다.");
		}
		if (fan == null) {
			throw new IllegalArgumentException("팬이 없습니다.");
		}
		if (entryOrder <= 0) {
			throw new IllegalArgumentException("이벤트 입장 순서가 올바르지 않습니다: " + entryOrder);
		}
		if (appliedAt == null) {
			throw new IllegalArgumentException("신청 일시가 없습니다.");
		}

		this.event = event;
		this.fan = fan;
		this.status = EventEntryStatus.APPLIED;
		this.entryOrder = entryOrder;
		this.appliedAt = appliedAt;
	}
}
