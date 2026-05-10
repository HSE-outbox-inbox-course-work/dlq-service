package com.dlq.dlq_service.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDateTime;

public class DeadLetterMessageDto {

    private Long messageId;

    private JsonNode payload;

    private String errorReason;

    private String sourceTopic;

    private LocalDateTime receivedAt;

    private String status;
}