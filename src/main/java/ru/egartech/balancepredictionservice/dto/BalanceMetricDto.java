package ru.egartech.balancepredictionservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BalanceMetricDto {
    private LocalDateTime time;
    private Long value;
    private BigDecimal riskCoefficient;
}
