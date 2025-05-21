package ru.egartech.balancepredictionservice.dto;

import lombok.Data;
import ru.egartech.balancepredictionservice.dto.enumeration.ProductionCalendarDayType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class ProductionCalendarDto {
    private UUID id;
    private LocalDate date;
    private ProductionCalendarDayType type;
    private BigDecimal riskCoefficient;
}
