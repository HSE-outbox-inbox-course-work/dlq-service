package com.dlq.dlq_service.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "dead_letter_queue")
public class DeadLetterMessageEntity {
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
    private TransferPayloadEntity payload;
}
