package ru.egartech.balancepredictionservice.dto;

import lombok.Data;
import lombok.ToString;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@ToString
public class BalanceDto {
    private UUID id;
    private BalanceProvider balanceProvider;
    private Long currentBalance;
    private Long predictionBalance;
    private Long balanceReplenishment;
    private Integer countHoursPrediction;
    private PredictionStatus predictionStatus;
    private Integer precisionPercentage;
    private LocalDateTime timestamp;
    private String idempotencyKey;
}
