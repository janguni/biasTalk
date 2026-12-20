package com.example.biasTalk.domain.event.repository;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.event.model.Event;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
    Optional<Event> findById(Long id);
    Event save(Event event);

    /**
     * {@code beginDateTime} ~ {@code endDateTime}에 진행하는 이벤트 목록 조회
     * @param celebrity 연예인
     * @param beginDateTime 이벤트 시작 일시
     * @param endDateTime 이벤트 종료 일시
     * @return {@code beginDateTime} ~ {@code endDateTime}에 진행하는 이벤트 목록
     */
    List<Event> findByCelebrityIdAndDate(Celebrity celebrity, LocalDateTime beginDateTime, LocalDateTime endDateTime);
}
