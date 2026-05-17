package com.dlq.dlq_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TransferPayloadRequest {
    private Integer amount;

    @JsonProperty("to_account")
    private String toAccount;

    @JsonProperty("transfer_id")
    private String transferId;

    @JsonProperty("from_account")
    private String fromAccount;
}
