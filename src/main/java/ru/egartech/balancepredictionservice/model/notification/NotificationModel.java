package ru.egartech.balancepredictionservice.model.notification;

import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Data
public class NotificationModel {
    private BigDecimal currentBalance;
    private BigDecimal predictionBalance;
    private BigDecimal delta;
    private Integer precision;
}
