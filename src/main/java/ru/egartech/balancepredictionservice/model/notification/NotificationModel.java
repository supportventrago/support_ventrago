package ru.egartech.balancepredictionservice.model.notification;

import lombok.Data;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.math.BigDecimal;

@Data
public class NotificationModel {
    private BalanceProvider balanceProvider;
    private BigDecimal currentBalance;
    private BigDecimal predictionBalance;
    private BigDecimal delta;
    private Integer precision;
}
