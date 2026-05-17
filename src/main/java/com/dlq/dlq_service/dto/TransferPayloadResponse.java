package com.dlq.dlq_service.dto;

import lombok.Data;

@Data
public class TransferPayloadResponse {

    private Long id;

    private Integer amount;

    private String toAccount;

    private String transferId;

    private String fromAccount;
}
