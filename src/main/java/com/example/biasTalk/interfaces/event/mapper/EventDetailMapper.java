package com.example.biasTalk.interfaces.event.mapper;

import com.example.biasTalk.application.service.queryDto.EventDetailQueryResult;
import com.example.biasTalk.global.config.MapStructConfig;
import com.example.biasTalk.interfaces.event.dto.EventDetailRspDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public abstract class EventDetailMapper {

	public abstract EventDetailRspDto toRspDto(EventDetailQueryResult queryResult);
}
