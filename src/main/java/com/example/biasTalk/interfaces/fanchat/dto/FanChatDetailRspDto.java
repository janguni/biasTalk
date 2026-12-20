package com.example.biasTalk.interfaces.fanchat.dto;

import com.example.biasTalk.domain.fanchat.model.FanChatPeriod;
import com.example.biasTalk.enums.FanChatStatus;

public record FanChatDetailRspDto(
    String fanChatName,
    FanChatPeriod fanChatPeriod,
    FanChatConstraintInfo fanChatConstraintInfo,
    FanChatStatus status,
    CelebrityInfo celebrityInfo
) {
    public record CelebrityInfo(long celebrityId, String celebrityName) {}
    public record FanChatConstraintInfo(int maxFans, int maxTime) {}
}
