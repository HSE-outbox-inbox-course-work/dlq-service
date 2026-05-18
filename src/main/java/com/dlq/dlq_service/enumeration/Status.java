package com.dlq.dlq_service.enumeration;

public enum Status {
    DEAD, REPROCESSING, RESTORED, RETRY_EXHAUSTED, SENT_TO_KAFKA
}
