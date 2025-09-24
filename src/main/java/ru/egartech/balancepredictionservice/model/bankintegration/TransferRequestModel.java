package ru.egartech.balancepredictionservice.model.bankintegration;

import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@ToString
public class TransferRequestModel {
    private AccountType from;
    private AccountType to;
    private BigDecimal amount;
    private String idempotencyKey;
}
