package ru.egartech.balancepredictionservice.model.balance;

import lombok.Data;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.time.LocalDateTime;

@Data
public class CurrentBalanceModel {
    private Long currentBalance;
    private LocalDateTime time;
    private BalanceProvider balanceProvider;
}
