package ru.egartech.balancepredictionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BalanceMetricDto {
    private LocalDateTime time;
    private Long value;
    private BigDecimal riskCoefficient;

    public BalanceMetricDto(LocalDateTime time, Long value) {
        this.time = time;
        this.value = value;
    }
}
