package com.example.biasTalk.repository.fanchat;

import com.example.biasTalk.domain.fanchat.model.FanChat;
import com.example.biasTalk.domain.fanchat.model.FanChatEntry;
import com.example.biasTalk.domain.fanchat.model.QFanChatEntry;
import com.example.biasTalk.domain.fanchat.repository.FanChatEntryRepository;
import com.example.biasTalk.enums.FanChatEntryStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class FanChatEntryRepositoryImpl implements FanChatEntryRepository {

    private final JPAQueryFactory queryFactory;
    private final FanChatEntryJpaRepository fanChatJpaRepository;

    @Override
    public FanChatEntry save(FanChatEntry fanChat) {
        return fanChatJpaRepository.save(fanChat);
    }

    @Override
    public long countByFanChatId(@NonNull FanChat fanChat) {
        Long count = queryFactory.select(QFanChatEntry.fanChatEntry.count())
            .from(QFanChatEntry.fanChatEntry)
            .where(QFanChatEntry.fanChatEntry.status.ne(FanChatEntryStatus.CANCEL)
                .and(QFanChatEntry.fanChatEntry.fanChat.eq(fanChat)))
            .fetchOne();
        return count != null ? count : 0L;
    }

    @Override
    public boolean existsByFanChatIdAndEmail(long fanChatId, String email) {
        return fanChatJpaRepository.existsByFanChatIdAndEmail(fanChatId, email);
    }

}
