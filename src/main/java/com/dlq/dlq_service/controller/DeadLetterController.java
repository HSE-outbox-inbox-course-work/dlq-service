package com.dlq.dlq_service.controller;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.service.DeadLetterService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    public List<DeadLetterMessageDto> getAllMessages() {
        return deadLetterService.getAllMessages();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DeadLetterMessageDto getMessageById(@PathVariable("id") Long id) {
        return deadLetterService.getMessageById(id);
    }

    @GetMapping("/status/{status}")
    @ResponseStatus(HttpStatus.OK)
    public List<DeadLetterMessageDto> getMessagesByStatus(@PathVariable("status") String status) {
        return deadLetterService.getMessagesByStatus(status);
    }

    @GetMapping("/sourcetopic/{sourceTopic}")
    @ResponseStatus(HttpStatus.OK)
    public List<DeadLetterMessageDto> getMessagesBySourceTopic(@PathVariable("sourceTopic") String sourceTopic) {
        return deadLetterService.getMessagesBySourceTopic(sourceTopic);
    }
}
