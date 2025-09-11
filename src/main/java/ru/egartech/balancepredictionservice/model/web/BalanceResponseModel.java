package ru.egartech.balancepredictionservice.model.web;

import lombok.Data;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class BalanceResponseModel {
    private UUID id;
    private BalanceProvider balanceProvider;
    private BigDecimal currentBalance;
    private BigDecimal predictionBalance;
    private BigDecimal balanceReplenishment;
    private Integer countHoursPrediction;
    private PredictionStatus predictionStatus;
    private Integer precisionPercentage;
    private LocalDateTime timestamp;
}
