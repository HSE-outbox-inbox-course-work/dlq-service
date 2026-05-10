package com.dlq.dlq_service.entity;

import com.dlq.dlq_service.enumeration.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(schema = "dead_letter_que")
public class DeadLetterMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private Long id;
    @Column(name = "message_id")
    private Long messageId;
    @Column(name = "payload", columnDefinition = "jsonb")
    private String payload;
    //private Payload payload;
    @Column(name = "error_reason")
    private String errorReason;
    @Column(name = "source_topic")
    private String sourceTopic;
    @Column(name = "received_at")
    private LocalDateTime receivedAt;
    @Column(name = "status")
    private Status status;
}
