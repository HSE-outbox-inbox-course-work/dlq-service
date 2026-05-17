package com.dlq.dlq_service.entity;

import com.dlq.dlq_service.enumeration.Status;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "dead_letter_queue")
public class DeadLetterMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonProperty("transfer_id")
    @Column(name = "transfer_id")
    private String transferId;

    @Column(name = "raw_payload", columnDefinition = "TEXT")
    private String rawPayload;

    @Column(name = "error")
    private String error;

    @JsonProperty("error_type")
    @Column(name = "error_type")
    private String errorType;

    @Column(name = "topic")
    private String topic;

    @Column(name = "timestamp")
    private Long timestamp;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "payload_id")
    private TransferPayload payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "retry_count")
    private Integer retryCount;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) { createdAt = LocalDateTime.now(); }
        if (retryCount == null) { retryCount = 0; }
        if (status == null) { status = Status.DEAD; }
    }
}
