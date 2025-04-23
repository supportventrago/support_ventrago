package ru.egartech.balancepredictionservice.model.balance;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class BalanceModel {
  private OffsetDateTime time;
  private BigDecimal value;
}

