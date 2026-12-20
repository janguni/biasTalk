package com.example.biasTalk.repository.event;

import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.model.EventEntry;
import com.example.biasTalk.domain.event.model.QEventEntry;
import com.example.biasTalk.domain.event.repository.EventEntryRepository;
import com.example.biasTalk.enums.EventEntryStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EventEntryRepositoryImpl implements EventEntryRepository {

    private final JPAQueryFactory queryFactory;
    private final EventEntryJpaRepository eventJpaRepository;

    @Override
    public EventEntry save(EventEntry event) {
        return eventJpaRepository.save(event);
    }

    @Override
    public long countByEventId(@NonNull Event event) {
        Long count = queryFactory.select(QEventEntry.eventEntry.count())
            .from(QEventEntry.eventEntry)
            .where(QEventEntry.eventEntry.status.ne(EventEntryStatus.CANCEL)
                .and(QEventEntry.eventEntry.event.eq(event)))
            .fetchOne();
        return count != null ? count : 0L;
    }

    @Override
    public boolean existsByEventIdAndEmail(long eventId, String email) {
        return eventJpaRepository.existsByEventIdAndEmail(eventId, email);
    }

}
