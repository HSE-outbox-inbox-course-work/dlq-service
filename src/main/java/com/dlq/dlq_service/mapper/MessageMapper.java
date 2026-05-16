package com.dlq.dlq_service.mapper;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.entity.DeadLetterMessageEntity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MessageMapper {

    @Mapping(target = "rawPayload", source = "payload")
    @Mapping(target = "payload", ignore = true)
    DeadLetterMessageEntity toEntity(DeadLetterMessageDto dto);

    @Mapping(target = "payload", source = "rawPayload")
    DeadLetterMessageDto toDto(DeadLetterMessageEntity entity);
}