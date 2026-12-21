package com.example.biasTalk.repository.fanchat;

import static com.example.biasTalk.domain.fanchat.model.QFanChatInfo.fanChatInfo;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import com.example.biasTalk.domain.fanchat.repository.FanChatInfoRepository;
import com.querydsl.core.types.dsl.DateTimeExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class FanChatInfoRepositoryImpl implements FanChatInfoRepository {

    private final JPAQueryFactory queryFactory;
    private final FanChatInfoJpaRepository fanChatInfoJpaRepository;

    @Override
    public Optional<FanChatInfo> findById(Long id) {
        return Optional.ofNullable(
            queryFactory
                .selectFrom(fanChatInfo)
                .where(
                    fanChatInfo.id.eq(id)
                )
                .fetchOne()
        );
    }

    @Override
    public FanChatInfo save(FanChatInfo fanChatInfo) {
		return fanChatInfoJpaRepository.save(fanChatInfo);
    }

    @Override
    public List<FanChatInfo> findByCelebrityIdAndDate(Celebrity celebrity, LocalDateTime beginDateTime, LocalDateTime endDateTime) {
        // 종료 일시는 저장하지 않으므로 시작 일시 + (정원 x 팬 당 대화 시간)으로 비교
        DateTimeExpression<LocalDateTime> fanChatEndDateTime = Expressions.dateTimeTemplate(LocalDateTime.class,
            "timestampadd(minute, {0} * {1}, {2})",
            fanChatInfo.maxFanCount, fanChatInfo.maxMinutePerFan, fanChatInfo.beginDateTime);

        return queryFactory
            .selectFrom(fanChatInfo)
            .where(
                fanChatInfo.celebrity.id.eq(celebrity.getId())
                .and(fanChatInfo.beginDateTime.loe(endDateTime))
                .and(fanChatEndDateTime.goe(beginDateTime))
            )
            .fetch();
    }
}
