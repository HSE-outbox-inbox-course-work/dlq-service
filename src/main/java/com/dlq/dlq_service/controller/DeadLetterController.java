package com.dlq.dlq_service.controller;

import com.dlq.dlq_service.dto.DeadLetterMessageResponse;
import com.dlq.dlq_service.dto.RetryResponse;
import com.dlq.dlq_service.service.DeadLetterService;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dlq")
@AllArgsConstructor
public class DeadLetterController {
    private final DeadLetterService deadLetterService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DeadLetterMessageResponse> getAllMessages() {
        return deadLetterService.getAllMessages();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DeadLetterMessageResponse getMessageById(@PathVariable("id") @Positive(message = "Id should be > 0.") Long id) {
        return deadLetterService.getMessageById(id);
    }

    @GetMapping("/errortype/{errorType}")
    @ResponseStatus(HttpStatus.OK)
    public List<DeadLetterMessageResponse> getMessagesByErrorType(@PathVariable("errorType") String errorType) {
        return deadLetterService.getMessagesByErrorType(errorType);
    }

    @GetMapping("/topic/{topic}")
    @ResponseStatus(HttpStatus.OK)
    public List<DeadLetterMessageResponse> getMessagesByTopic(@PathVariable("topic") String topic) {
        return deadLetterService.getMessagesByTopic(topic);
    }

    @PostMapping("/{id}/retry")
    @ResponseStatus(HttpStatus.OK)
    public RetryResponse retryPayloadToKafka(@PathVariable("id") @Positive(message = "Id should be > 0.") Long id) {
        return deadLetterService.retryPayloadToKafka(id);
    }
}
