package com.dlq.dlq_service.service;

import com.dlq.dlq_service.dto.TransferPayloadResponse;
import com.dlq.dlq_service.dto.UpdatePayloadRequest;
import com.dlq.dlq_service.entity.TransferPayload;
import com.dlq.dlq_service.mapper.TransferPayloadMapper;
import com.dlq.dlq_service.repository.TransferPayloadRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class TransferPayloadService {
    private final TransferPayloadRepository payloadRepository;
    private final TransferPayloadMapper payloadMapper;

    public List<TransferPayloadResponse> getAllPayloads() {
        List<TransferPayload> payloadEntities = payloadRepository.findAll();
        log.info("Payloads: {}", payloadEntities.size());
        return payloadEntities.stream().map(payloadMapper::toDto).toList();
    }

    public TransferPayloadResponse getPayloadById(Long id) {
        TransferPayload payloadEntity = payloadRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Payload with id = %d not found".formatted(id)));
        log.info("Payload with id = {}", id);
        return payloadMapper.toDto(payloadEntity);
    }
}
