package com.dlq.dlq_service.consumer;


import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;

@Slf4j
public class DeadLetterConsumer {
    @KafkaListener(topics = "dead-letter-queue")
    public void consume(String message) {
        log.info("Message: {}", message);
    }
}
