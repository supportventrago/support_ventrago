package ru.egartech.balancepredictionservice.dto;

import lombok.Data;

@Data
public class PredictDto {
    private Long lastMetricValue;
    private Long lastPredictionValue;
}
