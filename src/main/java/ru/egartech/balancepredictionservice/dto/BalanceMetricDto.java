package ru.egartech.balancepredictionservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BalanceMetricDto {
    private LocalDateTime time;
    private Long value;
}
