package com.dlq.dlq_service.service;

import com.dlq.dlq_service.dto.DeadLetterMessageRequest;
import com.dlq.dlq_service.dto.DeadLetterMessageResponse;
import com.dlq.dlq_service.dto.RetryResponse;
import com.dlq.dlq_service.dto.TransferPayloadRequest;
import com.dlq.dlq_service.dto.TransferPayloadResponse;
import com.dlq.dlq_service.dto.UpdatePayloadRequest;
import com.dlq.dlq_service.entity.DeadLetterMessage;
import com.dlq.dlq_service.entity.TransferPayload;
import com.dlq.dlq_service.enumeration.Status;
import com.dlq.dlq_service.mapper.MessageMapper;
import com.dlq.dlq_service.mapper.TransferPayloadMapper;
import com.dlq.dlq_service.repository.DeadLetterRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public void saveMessageToDLQ(DeadLetterMessageRequest message) throws JsonProcessingException {
        TransferPayloadRequest payloadDto = objectMapper.readValue(message.getPayload(), TransferPayloadRequest.class);
        log.info("Payload dto: {}", payloadDto);
        TransferPayload payloadEntity = transferPayloadMapper.toEntity(payloadDto);
        log.info("Payload entity: {}", payloadEntity);
        DeadLetterMessage messageEntity = messageMapper.toEntity(message);
        messageEntity.setRawPayload(message.getPayload());
        messageEntity.setPayload(payloadEntity);
        messageEntity.setStatus(Status.DEAD);
        DeadLetterMessage savedEntity = deadLetterRepository.save(messageEntity);
        log.info("Message: {} saved", savedEntity);
    }

    public List<DeadLetterMessageResponse> getAllMessages() {
        List<DeadLetterMessage> messageEntities = deadLetterRepository.findAll();
        log.info("Messages: {}", messageEntities.size());
        return messageEntities.stream().map(messageMapper::toDto).toList();
    }

    public DeadLetterMessageResponse getMessageById(Long id) {
        DeadLetterMessage messageEntity = deadLetterRepository.findById(id)
                .orElseThrow(() ->
                new EntityNotFoundException("Dead Message with id = %d not found".formatted(id)));
        log.info("Message with id = {}", id);
        return messageMapper.toDto(messageEntity);
    }

    public List<DeadLetterMessageResponse> getMessagesByErrorType(String errorType) {
        List<DeadLetterMessage> messageEntities = deadLetterRepository.findByErrorType(errorType);
        log.info("Messages with Error Type = {}: {}", errorType, messageEntities.size());
        return messageEntities.stream().map(messageMapper::toDto).toList();
    }

    public List<DeadLetterMessageResponse> getMessagesByTopic(String sourceTopic) {
        List<DeadLetterMessage> messageEntities = deadLetterRepository.findByTopic(sourceTopic);
        log.info("messages from sourceTopic = {}: {}", sourceTopic, messageEntities.size());
        return messageEntities.stream().map(messageMapper::toDto).toList();
    }

    @Transactional
    public TransferPayloadResponse updatePayload(Long messageId, UpdatePayloadRequest request) throws JsonProcessingException {
        DeadLetterMessage message = deadLetterRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Dead message with id = %d not found".formatted(messageId)));

        TransferPayload payload = message.getPayload();

        payload.setAmount(request.getAmount());
        payload.setToAccount(request.getToAccount());
        payload.setTransferId(request.getTransferId());
        payload.setFromAccount(request.getFromAccount());

        String rawJson = objectMapper.writeValueAsString(request);
        message.setRawPayload(rawJson);
        deadLetterRepository.save(message);

        return transferPayloadMapper.toDto(payload);
    }

    public RetryResponse retryPayloadToKafka(Long id) {
        DeadLetterMessage messageEntity = deadLetterRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Dead Message with id = %d not found".formatted(id)));

        if (messageEntity.getTopic() == null) {
            throw new IllegalStateException("Impossible retry: source topic of message is null");
        }

        if (messageEntity.getStatus() == Status.RETRY_EXHAUSTED || messageEntity.getRetryCount() >= MAX_RETRY_COUNT) {
            messageEntity.setStatus(Status.RETRY_EXHAUSTED);
            deadLetterRepository.save(messageEntity);

            throw new IllegalStateException("Retry limit exceeded for message id = " + id);
        }

        messageEntity.setStatus(Status.REPROCESSING);
        messageEntity.setRetryCount(messageEntity.getRetryCount() + 1);
        deadLetterRepository.save(messageEntity);
        log.info("Starting retry message with id = {}", id);

        try {
            String json = objectMapper.writeValueAsString(messageEntity.getPayload());
            kafkaTemplate.send(messageEntity.getTopic(), json).get();
            messageEntity.setStatus(Status.SENT_TO_KAFKA);
            deadLetterRepository.save(messageEntity);
            log.info("Message with id = {} sent to Kafka topic {}", id, messageEntity.getTopic());
            return new RetryResponse(messageEntity.getId(), messageEntity.getStatus().name(),
                    messageEntity.getRetryCount(), "Message successfully sent to Kafka");

        } catch (Exception e) {
            messageEntity.setStatus(Status.DEAD);
            deadLetterRepository.save(messageEntity);
            return new RetryResponse(messageEntity.getId(), messageEntity.getStatus().name(),
                    messageEntity.getRetryCount(), "Retry failed: " + e.getMessage());
        }
    }
}
