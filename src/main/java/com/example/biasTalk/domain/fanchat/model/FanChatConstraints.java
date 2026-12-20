package com.example.biasTalk.domain.fanchat.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class FanChatConstraints {

    @Column(name = "max_fans", nullable = false)
    private Integer maxFans;

    @Column(name = "max_time", nullable = false)
    private Integer maxTime; // 1명 당 최대 대화 시간(분)
}