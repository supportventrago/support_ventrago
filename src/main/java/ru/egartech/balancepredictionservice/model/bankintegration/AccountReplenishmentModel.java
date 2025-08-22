package ru.egartech.balancepredictionservice.model.bankintegration;

import lombok.Data;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.math.BigDecimal;

@Data
public class AccountReplenishmentModel {
    private BigDecimal amountReplenishment;
    private BalanceProvider balanceProvider;
}
