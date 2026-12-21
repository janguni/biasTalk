package com.example.biasTalk.domain.model;

import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import com.example.biasTalk.enums.FanChatStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "fan_chat_info_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class FanChatInfoHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fan_chat_id", nullable = false)
    private FanChatInfo fanChatInfo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 1)
    private FanChatStatus status; // 변경된 당시의 상태

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdDate; // 이력이 기록된 시간

    public FanChatInfoHistory(FanChatInfo fanChatInfo) {
        this.fanChatInfo = fanChatInfo;
        this.status = fanChatInfo.getStatus();
    }
}
