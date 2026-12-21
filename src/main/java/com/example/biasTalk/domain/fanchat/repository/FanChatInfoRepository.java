package com.example.biasTalk.domain.fanchat.repository;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FanChatInfoRepository {
    Optional<FanChatInfo> findById(Long id);
    FanChatInfo save(FanChatInfo fanChatInfo);

    /**
     * {@code beginDateTime} ~ {@code endDateTime}에 진행하는 팬 채팅 목록 조회
     * @param celebrity 연예인
     * @param beginDateTime 팬 채팅 시작 일시
     * @param endDateTime 팬 채팅 종료 일시
     * @return {@code beginDateTime} ~ {@code endDateTime}에 진행하는 팬 채팅 목록
     */
    List<FanChatInfo> findByCelebrityIdAndDate(Celebrity celebrity, LocalDateTime beginDateTime, LocalDateTime endDateTime);
}
