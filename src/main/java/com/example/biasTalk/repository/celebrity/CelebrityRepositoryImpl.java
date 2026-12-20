package com.example.biasTalk.repository.celebrity;


import static com.example.biasTalk.domain.celebrity.model.QCelebrity.celebrity;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.celebrity.repository.CelebrityRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CelebrityRepositoryImpl implements CelebrityRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public Optional<Celebrity> findById(Long id) {
        return Optional.ofNullable(
            queryFactory
                .selectFrom(celebrity)
                .where(
                    celebrity.id.eq(id)
                )
                .fetchOne()
        );
    }
}
