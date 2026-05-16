package com.dlq.dlq_service.service;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.dto.RetryResponseDto;
import com.dlq.dlq_service.dto.TransferMessageDto;
import com.dlq.dlq_service.entity.DeadLetterMessageEntity;
import com.dlq.dlq_service.entity.TransferPayloadEntity;
import com.dlq.dlq_service.enumeration.Status;
import com.dlq.dlq_service.mapper.MessageMapper;
import com.dlq.dlq_service.mapper.TransferPayloadMapper;
import com.dlq.dlq_service.repository.DeadLetterRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class DeadLetterService {
    private final MessageMapper messageMapper;
    private final DeadLetterRepository deadLetterRepository;
    private final ObjectMapper objectMapper;
    private final TransferPayloadMapper transferPayloadMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private static final int MAX_RETRY_COUNT = 3;

    public void saveMessageToDLQ(DeadLetterMessageDto message) throws JsonProcessingException {
        TransferMessageDto payloadDto = objectMapper.readValue(message.getPayload(), TransferMessageDto.class);
        log.info("Payload dto: {}", payloadDto);
        TransferPayloadEntity payloadEntity = transferPayloadMapper.toEntity(payloadDto);
        log.info("Payload entity: {}", payloadEntity);
        DeadLetterMessageEntity entity = messageMapper.toEntity(message);
        entity.setRawPayload(message.getPayload());
        entity.setPayload(payloadEntity);
        entity.setStatus(Status.DEAD);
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

    public RetryResponseDto retryPayloadToKafka(Long id) {
        DeadLetterMessageEntity messageEntity = deadLetterRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Dead Message with id = %d not found".formatted(id)));

        if (messageEntity.getStatus() == Status.RETRY_EXHAUSTED || messageEntity.getRetryCount() >= MAX_RETRY_COUNT) {
            messageEntity.setStatus(Status.RETRY_EXHAUSTED);
            deadLetterRepository.save(messageEntity);

            throw new IllegalStateException("Retry limit exceeded for message id = " + id);
        }

        messageEntity.setStatus(Status.REPROCESSING);
        messageEntity.setRetryCount(messageEntity.getRetryCount() + 1);
        log.info("Starting retry message with id = {}", id);

        try {
            kafkaTemplate.send(messageEntity.getTopic(), messageEntity.getRawPayload()).get();
            messageEntity.setStatus(Status.RESTORED);
            deadLetterRepository.save(messageEntity);
            log.info("Message with id = {} successfully restored", id);
            return new RetryResponseDto(messageEntity.getId(), messageEntity.getStatus().name(),
                    messageEntity.getRetryCount(), "Message successfully sent to Kafka");
        } catch (Exception e) {
            messageEntity.setStatus(Status.DEAD);
            deadLetterRepository.save(messageEntity);

            return new RetryResponseDto(messageEntity.getId(), messageEntity.getStatus().name(),
                    messageEntity.getRetryCount(), "Retry failed: " + e.getMessage());
        }

    }
}
