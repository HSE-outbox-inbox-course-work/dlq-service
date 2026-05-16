package com.dlq.dlq_service.service;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.dto.TransferMessageDto;
import com.dlq.dlq_service.entity.DeadLetterMessageEntity;
import com.dlq.dlq_service.entity.TransferPayloadEntity;
import com.dlq.dlq_service.mapper.MessageMapper;
import com.dlq.dlq_service.mapper.TransferPayloadMapper;
import com.dlq.dlq_service.repository.DeadLetterRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
@Validated
public class DeadLetterService {
    private final MessageMapper messageMapper;
    private final DeadLetterRepository deadLetterRepository;
    private final ObjectMapper objectMapper;
    private final TransferPayloadMapper transferPayloadMapper;

    public void saveMessageToDLQ(DeadLetterMessageDto message) throws JsonProcessingException {
        TransferMessageDto payloadDto = objectMapper.readValue(message.getPayload(), TransferMessageDto.class);
        log.info("Payload dto: {}", payloadDto);
        TransferPayloadEntity payloadEntity = transferPayloadMapper.toEntity(payloadDto);
        log.info("Payload entity: {}", payloadEntity);
        DeadLetterMessageEntity entity = messageMapper.toEntity(message);
        entity.setRawPayload(message.getPayload());
        entity.setPayload(payloadEntity);
        DeadLetterMessageEntity savedEntity = deadLetterRepository.save(entity);
        log.info("Message: {} saved", savedEntity);
    }

    public List<DeadLetterMessageDto> getAllMessages() {
        List<DeadLetterMessageEntity> deadLetterMessageEntities = deadLetterRepository.findAll();
        log.info("Messages: {}", deadLetterMessageEntities.size());
        return deadLetterMessageEntities.stream().map(messageMapper::toDto).toList();
    }

    public DeadLetterMessageDto getMessageById(Long id) {
        DeadLetterMessageEntity deadLetterMessageEntity = deadLetterRepository.findById(id)
                .orElseThrow(() ->
                new EntityNotFoundException("Dead Message with id = %d not found".formatted(id)));
        log.info("Message with id = {}", id);
        return messageMapper.toDto(deadLetterMessageEntity);
    }

    public List<DeadLetterMessageDto> getMessagesByErrorType(String errorType) {
        List<DeadLetterMessageEntity> deadLetterMessageEntityList = deadLetterRepository.findByErrorType(errorType);
        log.info("Messages with Error Type = {}: {}", errorType, deadLetterMessageEntityList.size());
        return deadLetterMessageEntityList.stream().map(messageMapper::toDto).toList();
    }

    public List<DeadLetterMessageDto> getMessagesByTopic(String sourceTopic) {
        List<DeadLetterMessageEntity> deadLetterMessageEntityList = deadLetterRepository.findByTopic(sourceTopic);
        log.info("messages from sourceTopic = {}: {}", sourceTopic, deadLetterMessageEntityList.size());
        return deadLetterMessageEntityList.stream().map(messageMapper::toDto).toList();
    }
}
