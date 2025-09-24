package ru.egartech.balancepredictionservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class IntervalForGetTransactionDto {
    private LocalDateTime startIntervalForGetTransaction;
    private LocalDateTime endIntervalForGetTransaction;
}
