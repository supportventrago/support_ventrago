package ru.egartech.balancepredictionservice.dto;

import lombok.Data;
import lombok.ToString;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;

import java.math.BigDecimal;

@Data
@ToString
public class PredictionDto {
    private BigDecimal currentBalance;
    private BigDecimal predictionBalance;
    private BigDecimal delta;
    private PredictionStatus status;
    private Integer precision;
}
