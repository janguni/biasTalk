package com.example.biasTalk.interfaces.fanchat.mapper;

import com.example.biasTalk.application.service.commandDto.FanChatRegisterCommand;
import com.example.biasTalk.domain.celebrity.model.Celebrity;
import com.example.biasTalk.global.config.MapStructConfig;
import com.example.biasTalk.interfaces.fanchat.dto.FanChatRegisterReqDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface FanChatCreateMapper {

    FanChatRegisterCommand toCommand(FanChatRegisterReqDto reqDto);
}
