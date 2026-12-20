package com.example.biasTalk.interfaces.fanchat.mapper;

import com.example.biasTalk.application.service.queryDto.FanChatDetailQueryResult;
import com.example.biasTalk.global.config.MapStructConfig;
import com.example.biasTalk.interfaces.fanchat.dto.FanChatDetailRspDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public abstract class FanChatDetailMapper {

	public abstract FanChatDetailRspDto toRspDto(FanChatDetailQueryResult queryResult);
}
