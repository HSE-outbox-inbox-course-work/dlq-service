package com.dlq.dlq_service.service;

import com.dlq.dlq_service.dto.TransferMessageDto;
import com.dlq.dlq_service.entity.DeadLetterMessageEntity;
import com.dlq.dlq_service.entity.TransferPayloadEntity;
import com.dlq.dlq_service.mapper.TransferPayloadMapper;
import com.dlq.dlq_service.repository.TransferPayloadRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class TransferPayloadService {
    private final TransferPayloadRepository payloadRepository;
    private final TransferPayloadMapper payloadMapper;

    public List<TransferMessageDto> getAllPayloads() {
        List<TransferPayloadEntity> payloadEntities = payloadRepository.findAll();
        log.info("Payloads: {}", payloadEntities.size());
        return payloadEntities.stream().map(payloadMapper::toDto).toList();
    }

    public TransferMessageDto getPayloadById(Long id) {
        TransferPayloadEntity payloadEntity = payloadRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Payload with id = %d not found".formatted(id)));
        log.info("Payload with id = {}", id);
        return payloadMapper.toDto(payloadEntity);
    }
}
