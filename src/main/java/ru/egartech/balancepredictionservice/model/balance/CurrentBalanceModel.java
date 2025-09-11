package ru.egartech.balancepredictionservice.model.balance;

import lombok.Data;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CurrentBalanceModel {
    private BigDecimal currentBalance;
    private LocalDateTime time;
    private BalanceProvider balanceProvider;
}
