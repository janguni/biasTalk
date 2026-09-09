package com.example.biasTalk.domain.event.model;

import com.example.biasTalk.application.service.commandDto.EventEntryCommand;
import com.example.biasTalk.domain.fan.model.Fan;
import com.example.biasTalk.enums.EventEntryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

@Entity
@Table(name = "event_entry")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventEntry { // TODO: 주기적으로 삭제 ?

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "celebrity_id", nullable = false)
	private Event event;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "fan_id", nullable = false)
	private Fan fan;

	@Column(name = "status", nullable = false)
	private EventEntryStatus status;

	@Column(name = "entry_order", nullable = false)
	private int entryOrder; // 입장 순서

	@CreatedDate
	@Column(updatable = false)
	private LocalDateTime regDate;

	@LastModifiedDate
	private LocalDateTime modDate;

	public EventEntry(Event event, Fan fan, int entryOrder) {
		this.event = event;
		this.fan = fan;
		this.status = EventEntryStatus.APPLIED;
		this.entryOrder = entryOrder;
	}
}
