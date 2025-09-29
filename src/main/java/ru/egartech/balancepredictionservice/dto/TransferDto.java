package ru.egartech.balancepredictionservice.dto;

import lombok.Data;
import ru.egartech.balancepredictionservice.dto.enumeration.AccountType;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.TransferStatus;

import java.util.UUID;

@Data
public class TransferDto {
    private UUID id;
    private BalanceProvider balanceProvider;
    private UUID transferId;
    private AccountType from;
    private AccountType to;
    private Long amount;
    private TransferStatus status;
    private String idempotencyKey;
    private BalanceDto predictedBalance;
}
