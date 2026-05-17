package com.dlq.dlq_service.controller;

import com.dlq.dlq_service.dto.TransferPayloadResponse;
import com.dlq.dlq_service.service.TransferPayloadService;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/payload")
@AllArgsConstructor
public class TransferPayloadController {
    private final TransferPayloadService transferPayloadService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<TransferPayloadResponse> getAllPayloads() {
        return transferPayloadService.getAllPayloads();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TransferPayloadResponse getPayloadById(@PathVariable("id") @Positive(message = "Id should be > 0.") Long id) {
        return transferPayloadService.getPayloadById(id);
    }
}
