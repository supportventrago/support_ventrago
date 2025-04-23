package ru.egartech.balancepredictionservice.model.calendar;

import lombok.Data;
import ru.egartech.balancepredictionservice.model.pagination.PaginationModel;

import java.util.List;

/**
 * Calendar
 */
@Data
public class CalendarModel {
  private List<WorkingTimeIntervalModel> data;
  private PaginationModel pagination;
}

