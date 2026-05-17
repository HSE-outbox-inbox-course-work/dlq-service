package com.dlq.dlq_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DeadLetterMessageRequest {
    @JsonProperty("transfer_id")
    private String transferId;

    private String payload;

    private String error;

    @JsonProperty("error_type")
    private String errorType;

    private String topic;

    private Long timestamp;
}