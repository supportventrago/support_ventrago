package ru.egartech.balancepredictionservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MetricDto {
    private LocalDateTime time;
    private Long value;
}
