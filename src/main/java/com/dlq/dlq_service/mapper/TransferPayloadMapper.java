package com.dlq.dlq_service.mapper;

import com.dlq.dlq_service.dto.TransferMessageDto;
import com.dlq.dlq_service.entity.TransferPayloadEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransferPayloadMapper {

    TransferPayloadEntity toEntity(TransferMessageDto dto);

    TransferMessageDto toDto(TransferPayloadEntity entity);
}