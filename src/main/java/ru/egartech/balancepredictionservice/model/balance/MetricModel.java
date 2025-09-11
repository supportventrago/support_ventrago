package ru.egartech.balancepredictionservice.model.balance;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MetricModel {
  private LocalDateTime time;
  private BigDecimal value;
}

