package com.example.biasTalk.application.service.queryDto;

import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.domain.fanchat.model.FanChatInfo;
import com.example.biasTalk.enums.FanChatStatus;
import java.time.LocalDateTime;

/**
 * 팬 채팅 상세 정보 조회 결과 (Record)
 */
public record FanChatDetailQueryResult(
    String fanChatName,
    LocalDateTime beginDateTime,
    FanChatConstraintInfo fanChatConstraintInfo,
    FanChatStatus status,
    CelebrityInfo celebrityInfo
) {
    public record CelebrityInfo(long celebrityId, String celebrityName) {}
    public record FanChatConstraintInfo(int maxFans, int maxTime) {}

    public static FanChatDetailQueryResult of(FanChatInfo fanChatInfo) {
        Celebrity celebrity = fanChatInfo.getCelebrity();
        
        return new FanChatDetailQueryResult(
            fanChatInfo.getFanChatName(),
            fanChatInfo.getBeginDateTime(),
            new FanChatConstraintInfo(fanChatInfo.getMaxFanCount(), fanChatInfo.getMaxMinutePerFan()),
            fanChatInfo.getStatus(),
            new CelebrityInfo(celebrity.getId(), celebrity.getName())
        );
    }
}
