package com.example.biasTalk.repository.fanchat;

import static com.example.biasTalk.domain.fanchat.model.QFanChat.fanChat;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChat;
import com.example.biasTalk.domain.fanchat.repository.FanChatRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class FanChatRepositoryImpl implements FanChatRepository {

    private final JPAQueryFactory queryFactory;
    private final FanChatJpaRepository fanChatJpaRepository;

    @Override
    public Optional<FanChat> findById(Long id) {
        return Optional.ofNullable(
            queryFactory
                .selectFrom(fanChat)
                .where(
                    fanChat.id.eq(id)
                )
                .fetchOne()
        );
    }

    @Override
    public FanChat save(FanChat fanChat) {
		return fanChatJpaRepository.save(fanChat);
    }

    @Override
    public List<FanChat> findByCelebrityIdAndDate(Celebrity celebrity, LocalDateTime beginDateTime, LocalDateTime endDateTime) {
        return queryFactory
            .selectFrom(fanChat)
            .where(
                fanChat.celebrity.id.eq(celebrity.getId())
                .and(fanChat.fanChatPeriod.beginDateTime.loe(endDateTime))
                .and(fanChat.fanChatPeriod.endDateTime.goe(beginDateTime))
            )
            .fetch();
    }
}
