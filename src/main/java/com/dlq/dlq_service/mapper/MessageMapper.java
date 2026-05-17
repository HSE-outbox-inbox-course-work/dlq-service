package com.dlq.dlq_service.mapper;

import com.dlq.dlq_service.dto.DeadLetterMessageRequest;
import com.dlq.dlq_service.dto.DeadLetterMessageResponse;
import com.dlq.dlq_service.entity.DeadLetterMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = TransferPayloadMapper.class)
public interface MessageMapper {

    @Mapping(target = "rawPayload", source = "payload")
    @Mapping(target = "payload", ignore = true)
    DeadLetterMessage toEntity(DeadLetterMessageRequest dto);

    @Mapping(target = "payload", source = "payload")
    DeadLetterMessageResponse toDto(DeadLetterMessage entity);
}