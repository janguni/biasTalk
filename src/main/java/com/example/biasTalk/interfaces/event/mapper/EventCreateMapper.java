package com.example.biasTalk.interfaces.event.mapper;

import com.example.biasTalk.application.service.commandDto.EventRegisterCommand;
import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.global.config.MapStructConfig;
import com.example.biasTalk.interfaces.event.dto.EventRegisterReqDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface EventCreateMapper {

    EventRegisterCommand toCommand(EventRegisterReqDto reqDto);
}
