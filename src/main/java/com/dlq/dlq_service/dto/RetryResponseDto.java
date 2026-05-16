package com.dlq.dlq_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RetryResponseDto {
    private Long id;
    private String status;
    private Integer retryCount;
    private String message;
}