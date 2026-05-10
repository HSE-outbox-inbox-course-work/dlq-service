package com.dlq.dlq_service.consumer;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.service.DeadLetterService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;

@Slf4j
@AllArgsConstructor
public class DeadLetterConsumer {
    private final DeadLetterService deadLetterService;

    @KafkaListener(topics = "dead-letter-queue")
    public void consume(@Valid DeadLetterMessageDto message) {
        deadLetterService.saveMessageToDLQ(message);
    }
}
