package ru.egartech.balancepredictionservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkingTimeIntervalDto {
    private LocalDateTime start;
    private LocalDateTime end;
}
