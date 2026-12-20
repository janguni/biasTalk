package com.example.biasTalk.application.service.queryDto;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChat;
import com.example.biasTalk.domain.fanchat.model.FanChatPeriod;
import com.example.biasTalk.enums.FanChatStatus;

/**
 * 팬 채팅 상세 정보 조회 결과 (Record)
 */
public record FanChatDetailQueryResult(
    String fanChatName,
    FanChatPeriod fanChatPeriod,
    FanChatConstraintInfo fanChatConstraintInfo,
    FanChatStatus status,
    CelebrityInfo celebrityInfo
) {
    public record CelebrityInfo(long celebrityId, String celebrityName) {}
    public record FanChatConstraintInfo(int maxFans, int maxTime) {}

    public static FanChatDetailQueryResult of(FanChat fanChat) {
        Celebrity celebrity = fanChat.getCelebrity();
        
        return new FanChatDetailQueryResult(
            fanChat.getFanChatName(),
            fanChat.getFanChatPeriod(),
            new FanChatConstraintInfo(fanChat.getMaxFanCount(), fanChat.getMaxMinutePerFan()),
            fanChat.getStatus(),
            new CelebrityInfo(celebrity.getId(), celebrity.getName())
        );
    }
}
