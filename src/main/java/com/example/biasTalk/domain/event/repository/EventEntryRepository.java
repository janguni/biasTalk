package com.example.biasTalk.domain.event.repository;

import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.model.EventEntry;
import org.springframework.lang.NonNull;

public interface EventEntryRepository {
    EventEntry save(EventEntry event);

    long countByEventId(@NonNull Event event);

    /**
     * 이벤트 신청 내역 존재 확인
     * @param eventId 이벤트 ID
     * @param email 이메일
     * @return 이벤트 신청 내역 존재 여부
     */
    boolean existsByEventIdAndEmail(long eventId, String email);
}
