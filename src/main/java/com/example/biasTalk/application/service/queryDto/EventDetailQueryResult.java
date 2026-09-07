package com.example.biasTalk.application.service.queryDto;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.model.EventPeriod;
import com.example.biasTalk.enums.EventStatus;

/**
 * 이벤트 상세 정보 조회 결과 (Record)
 */
public record EventDetailQueryResult(
    String eventName,
    EventPeriod eventPeriod,
    EventConstraintInfo eventConstraintInfo,
    EventStatus status,
    CelebrityInfo celebrityInfo
) {
    public record CelebrityInfo(long celebrityId, String celebrityName) {}
    public record EventConstraintInfo(int maxFans, int maxTime) {}

    public static EventDetailQueryResult of(Event event) {
        Celebrity celebrity = event.getCelebrity();
        
        return new EventDetailQueryResult(
            event.getEventName(),
            event.getEventPeriod(),
            new EventConstraintInfo(event.getMaxFanCount(), event.getMaxMinutePerFan()),
            event.getStatus(),
            new CelebrityInfo(celebrity.getId(), celebrity.getName())
        );
    }
}
