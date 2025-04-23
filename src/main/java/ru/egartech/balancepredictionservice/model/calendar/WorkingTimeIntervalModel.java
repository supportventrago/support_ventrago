package ru.egartech.balancepredictionservice.model.calendar;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class WorkingTimeIntervalModel {
  private OffsetDateTime start;
  private OffsetDateTime end;
}

