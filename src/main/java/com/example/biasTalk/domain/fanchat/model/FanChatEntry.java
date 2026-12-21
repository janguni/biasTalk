package com.example.biasTalk.domain.fanchat.model;

import com.example.biasTalk.enums.FanChatEntryStatus;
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
	name = "fan_chat_entry",
	uniqueConstraints = @UniqueConstraint(name = FanChatEntry.UK_FAN_CHAT_EMAIL, columnNames = {"fan_chat_id", "email"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class FanChatEntry { // TODO: 주기적으로 삭제 ?

	/** 한 팬 채팅에 같은 이메일로 한 번만 신청 가능 (fan_chat_id + email 유니크) */
	public static final String UK_FAN_CHAT_EMAIL = "uk_fan_chat_entry_fan_chat_email";
	public static final int MAX_EMAIL_LENGTH = 254;
	public static final int MAX_NICKNAME_LENGTH = 12;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "fan_chat_id", nullable = false)
	private FanChatInfo fanChatInfo;

	@Column(name = "email", nullable = false, length = MAX_EMAIL_LENGTH)
	private String email;

	@Column(name = "nickname", nullable = false, length = MAX_NICKNAME_LENGTH)
	private String nickname;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private FanChatEntryStatus status;

	@Column(name = "entry_order", nullable = false)
	private int entryOrder; // 입장 순서

	@Column(name = "applied_at", nullable = false)
	private LocalDateTime appliedAt; // 실제 신청 일시 (DB 저장 일시와 다를 수 있음)

	@CreatedDate
	@Column(updatable = false)
	private LocalDateTime regDate;

	@LastModifiedDate
	private LocalDateTime modDate;

	public FanChatEntry(FanChatInfo fanChatInfo, String email, String nickname, int entryOrder, LocalDateTime appliedAt) {
		if (fanChatInfo == null) {
			throw new IllegalArgumentException("팬 채팅이 없습니다.");
		}
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("이메일이 없습니다.");
		}
		if (nickname == null || nickname.isBlank()) {
			throw new IllegalArgumentException("닉네임이 없습니다.");
		}
		if (entryOrder <= 0) {
			throw new IllegalArgumentException("팬 채팅 입장 순서가 올바르지 않습니다: " + entryOrder);
		}
		if (appliedAt == null) {
			throw new IllegalArgumentException("신청 일시가 없습니다.");
		}

		this.fanChatInfo = fanChatInfo;
		this.email = email;
		this.nickname = nickname;
		this.status = FanChatEntryStatus.APPLIED;
		this.entryOrder = entryOrder;
		this.appliedAt = appliedAt;
	}
}
