package com.example.biasTalk.interfaces.fanchat.dto;

import com.example.biasTalk.enums.FanChatStatus;
import java.time.LocalDateTime;

public record FanChatDetailRspDto(
    String fanChatName,
    LocalDateTime beginDateTime,
    FanChatConstraintInfo fanChatConstraintInfo,
    FanChatStatus status,
    CelebrityInfo celebrityInfo
) {
    public record CelebrityInfo(long celebrityId, String celebrityName) {}
    public record FanChatConstraintInfo(int maxFans, int maxTime) {}
}
