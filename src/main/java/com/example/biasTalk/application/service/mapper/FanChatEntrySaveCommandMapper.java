package com.example.biasTalk.application.service.mapper;

import com.example.biasTalk.application.service.commandDto.FanChatEntrySaveCommand;
import com.example.biasTalk.global.config.MapStructConfig;
import java.util.Map;
import org.mapstruct.Mapper;

/**
 * 신청 내역 스트림 메시지(fields) → 저장 커맨드 매핑
 * <p>Map의 key(fanChatId, email, nickname, entryOrder, appliedAt)를 같은 이름의 필드에 매핑하고, 문자열은 각 타입으로 변환한다.</p>
 */
@Mapper(config = MapStructConfig.class)
public interface FanChatEntrySaveCommandMapper {

	FanChatEntrySaveCommand toCommand(Map<String, String> fanChatEntryStreamMessageFields);
}
