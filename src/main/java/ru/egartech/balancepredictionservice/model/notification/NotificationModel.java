package ru.egartech.balancepredictionservice.model.notification;

import lombok.Data;
import lombok.ToString;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.math.BigDecimal;

@Data
@ToString
public class NotificationModel {
    private BalanceProvider balanceProvider;
    private BigDecimal currentBalance;
    private BigDecimal predictionBalance;
    private BigDecimal delta;
    private Integer precision;
}
