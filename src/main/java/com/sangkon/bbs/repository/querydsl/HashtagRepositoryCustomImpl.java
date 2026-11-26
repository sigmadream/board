package com.sangkon.bbs.repository.querydsl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.sangkon.bbs.domain.QHashtag;
import jakarta.persistence.EntityManager;

import java.util.List;

public class HashtagRepositoryCustomImpl implements HashtagRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    public HashtagRepositoryCustomImpl(EntityManager entityManager) {
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    @Override
    public List<String> findAllHashtagNames() {
        QHashtag hashtag = QHashtag.hashtag;

        return queryFactory
                .select(hashtag.hashtagName)
                .from(hashtag)
                .fetch();
    }

}
