package com.example.biasTalk.interfaces.event.dto;

import com.example.biasTalk.domain.event.model.EventPeriod;
import com.example.biasTalk.enums.EventStatus;

public record EventDetailRspDto(
    String eventName,
    EventPeriod eventPeriod,
    EventConstraintInfo eventConstraintInfo,
    EventStatus status,
    CelebrityInfo celebrityInfo
) {
    public record CelebrityInfo(long celebrityId, String celebrityName) {}
    public record EventConstraintInfo(int maxFans, int maxTime) {}
}
