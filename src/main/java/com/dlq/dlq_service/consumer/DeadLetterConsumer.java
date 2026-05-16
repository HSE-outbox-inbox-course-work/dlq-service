package com.dlq.dlq_service.consumer;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.dto.TransferMessageDto;
import com.dlq.dlq_service.service.DeadLetterService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@AllArgsConstructor
@Component
public class DeadLetterConsumer {
    private final DeadLetterService deadLetterService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "dead-letter-queue")
    public void consume(@Valid DeadLetterMessageDto message) throws JsonProcessingException {
//        TransferMessageDto payload = objectMapper.readValue(message.getPayload(), TransferMessageDto.class);
        deadLetterService.saveMessageToDLQ(message);
    }
}
