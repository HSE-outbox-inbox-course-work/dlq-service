package com.dlq.dlq_service.consumer;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.service.DeadLetterService;
import com.fasterxml.jackson.core.JsonProcessingException;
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

    @KafkaListener(topics = "dead-letter-queue")
    public void consume(@Valid DeadLetterMessageDto message) throws JsonProcessingException {
        deadLetterService.saveMessageToDLQ(message);
    }
}
