package ru.egartech.balancepredictionservice.model.balance;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Объект баланса
 */
@Data
public class BalanceModel {
  private OffsetDateTime time;
  private BigDecimal value;
}

