package com.example.biasTalk.repository.event;

import static com.example.biasTalk.domain.event.model.QEvent.event;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.event.model.Event;
import com.example.biasTalk.domain.event.repository.EventRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EventRepositoryImpl implements EventRepository {

    private final JPAQueryFactory queryFactory;
    private final EventJpaRepository eventJpaRepository;

    @Override
    public Optional<Event> findById(Long id) {
        return Optional.ofNullable(
            queryFactory
                .selectFrom(event)
                .where(
                    event.id.eq(id)
                )
                .fetchOne()
        );
    }

    @Override
    public Event save(Event event) {
		return eventJpaRepository.save(event);
    }

    @Override
    public List<Event> findByCelebrityIdAndDate(Celebrity celebrity, LocalDateTime beginDateTime, LocalDateTime endDateTime) {
        return queryFactory
            .selectFrom(event)
            .where(
                event.celebrity.id.eq(celebrity.getId())
                .and(event.eventPeriod.beginDateTime.loe(endDateTime))
                .and(event.eventPeriod.endDateTime.goe(beginDateTime))
            )
            .fetch();
    }
}
