package ru.egartech.balancepredictionservice.model.calendar;

import lombok.Data;

import java.time.OffsetDateTime;

/**
 * Временной интервал работы организаций (для интервала в течении одного дня указывается одинаковая дата в start и end)
 */
@Data
public class WorkingTimeIntervalModel {
  private OffsetDateTime start;
  private OffsetDateTime end;
}

