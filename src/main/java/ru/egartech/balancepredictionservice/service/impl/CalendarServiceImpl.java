package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.client.CalendarServiceClient;
import ru.egartech.balancepredictionservice.dto.WorkingTimeIntervalDto;
import ru.egartech.balancepredictionservice.mapper.CalendarMapper;
import ru.egartech.balancepredictionservice.model.calendar.CalendarModel;
import ru.egartech.balancepredictionservice.service.CalendarService;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CalendarServiceImpl implements CalendarService {

    @Value("${application.external-service.calendar-service.months-before-today}")
    private int monthsBeforeToday;
    @Value("${application.external-service.calendar-service.months-after-today}")
    private int monthsAfterToday;
    @Value("${application.external-service.calendar-service.page-index}")
    private int pageIndex;
    @Value("${application.external-service.calendar-service.size-page}")
    private int sizePage;

    private final CalendarServiceClient calendarServiceClient;
    private final CalendarMapper calendarMapper;

    @Override
    public List<WorkingTimeIntervalDto> getCalendar() {
        log.debug("Начало работы метода getCalendar() сервиса CalendarServiceImpl");
        CalendarModel calendarModel = calendarServiceClient.getCalendar(monthsBeforeToday, monthsAfterToday, pageIndex, sizePage);
        List<WorkingTimeIntervalDto> workingTimeIntervalDtos = new ArrayList<>(calendarMapper.mapModelListToDtoList(calendarModel.getData()));
        int totalPages = calendarModel.getPagination().getTotalPages();
        if (totalPages > 1) {
            for (int i = 2; i <= totalPages; i++) {
                CalendarModel secondCalendarModel =
                        calendarServiceClient.getCalendar(monthsBeforeToday, monthsAfterToday, i, calendarModel.getPagination().getSizePage());
                workingTimeIntervalDtos.addAll(calendarMapper.mapModelListToDtoList(secondCalendarModel.getData()));
            }
        }
        log.debug("Окончание работы метода getCalendar() сервиса CalendarServiceImpl");
        return workingTimeIntervalDtos;
    }
}
