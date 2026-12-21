package com.example.biasTalk.domain.fanchat.repository;

import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import com.example.biasTalk.domain.fanchat.model.FanChatEntry;
import org.springframework.lang.NonNull;

public interface FanChatEntryRepository {
    FanChatEntry save(FanChatEntry fanChatEntry);

    long countByFanChatId(@NonNull FanChatInfo fanChatInfo);

    /**
     * 팬 채팅 신청 내역 존재 확인
     * @param fanChatId 팬 채팅 ID
     * @param email 이메일
     * @return 팬 채팅 신청 내역 존재 여부
     */
    boolean existsByFanChatIdAndEmail(long fanChatId, String email);
}
