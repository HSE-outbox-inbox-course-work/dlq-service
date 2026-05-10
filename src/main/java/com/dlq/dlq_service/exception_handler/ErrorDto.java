package com.dlq.dlq_service.exception_handler;

import java.time.LocalDateTime;

public record ErrorDto(String errorMessage, String errorDescription, LocalDateTime dateTime) {
}
