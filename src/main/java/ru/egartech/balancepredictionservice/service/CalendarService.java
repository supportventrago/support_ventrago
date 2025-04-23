package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.WorkingTimeIntervalDto;

import java.util.List;

public interface CalendarService {
    List<WorkingTimeIntervalDto> getCalendar();
}
