package ru.egartech.balancepredictionservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BalanceDto {
    private LocalDateTime time;
    private Long value;
}
