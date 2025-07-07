package ru.egartech.balancepredictionservice.model.balance;

import lombok.Data;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.time.OffsetDateTime;

@Data
public class CurrentBalanceModel {
    private Long currentBalance;
    private OffsetDateTime time;
    private BalanceProvider balanceProvider;
}
