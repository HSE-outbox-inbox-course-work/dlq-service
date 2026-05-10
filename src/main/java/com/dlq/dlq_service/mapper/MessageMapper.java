package com.dlq.dlq_service.mapper;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.entity.DeadLetterMessageEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MessageMapper {
    DeadLetterMessageEntity toEntity(DeadLetterMessageDto dto);

    DeadLetterMessageDto toDto(DeadLetterMessageEntity entity);
}
