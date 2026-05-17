package com.dlq.dlq_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeadLetterMessageRequest {
    @JsonProperty("transfer_id")
    @NotNull(message = "Message Id should be Not Null")
    private String transferId;

    @NotNull(message = "Payload should be Not Null")
    private String payload;

    @NotNull(message = "Payload should be Not Null")
    private String error;

    @JsonProperty("error_type")
    @NotNull(message = "Error Type should be Not Null")
    private String errorType;

    @NotNull(message = "Source Topic should be Not Null")
    private String topic;

    @NotNull(message = "Received Time should be Not Null")
    private Long timestamp;
}