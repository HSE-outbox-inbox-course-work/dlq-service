package com.dlq.dlq_service.dto;

import com.dlq.dlq_service.enumeration.Status;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class DeadLetterMessageDto {
    @NotNull(message = "Message Id should be Not Null")
    private Long messageId;
    @NotNull(message = "Payload should be Not Null")
    private JsonNode payload;
    @NotNull(message = "Error Reason should be Not Null")
    private String errorReason;
    @NotNull(message = "Source Topic should be Not Null")
    private String sourceTopic;
    @NotNull(message = "Received Time should be Not Null")
    private LocalDateTime receivedAt;
    @NotNull(message = "Status should be Not Null")
    private Status status;
}