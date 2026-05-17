package com.dlq.dlq_service.mapper;

import com.dlq.dlq_service.dto.TransferPayloadRequest;
import com.dlq.dlq_service.dto.TransferPayloadResponse;
import com.dlq.dlq_service.entity.TransferPayload;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransferPayloadMapper {

    TransferPayload toEntity(TransferPayloadRequest dto);

    TransferPayloadResponse toDto(TransferPayload entity);
}