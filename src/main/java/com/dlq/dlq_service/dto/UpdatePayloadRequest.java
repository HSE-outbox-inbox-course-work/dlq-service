package com.dlq.dlq_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class UpdatePayloadRequest {

    @NotNull
    @Positive
    private Integer amount;

    @NotBlank
    @JsonProperty("to_account")
    private String toAccount;

    @NotBlank
    @JsonProperty("transfer_id")
    private String transferId;

    @NotBlank
    @JsonProperty("from_account")
    private String fromAccount;
}