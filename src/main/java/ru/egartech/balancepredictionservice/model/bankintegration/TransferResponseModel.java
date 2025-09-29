package ru.egartech.balancepredictionservice.model.bankintegration;

import lombok.Data;
import lombok.ToString;
import ru.egartech.balancepredictionservice.dto.enumeration.AccountType;
import ru.egartech.balancepredictionservice.dto.enumeration.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@ToString
public class TransferResponseModel {
    private UUID id;
    private TransferStatus status;
    private BigDecimal amount;
    private AccountType from;
    private AccountType to;
    private LocalDateTime timestamp;
}
