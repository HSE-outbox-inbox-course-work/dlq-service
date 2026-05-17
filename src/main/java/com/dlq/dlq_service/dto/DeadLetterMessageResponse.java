package com.dlq.dlq_service.dto;

import com.dlq.dlq_service.enumeration.Status;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeadLetterMessageResponse {

    private Long id;

    private String transferId;

    private String rawPayload;

    private String error;

    private String errorType;

    private String topic;

    private Long timestamp;

    private TransferPayloadRequest payload;

    private Status status;

    private LocalDateTime createdAt;

    private Integer retryCount;
}
