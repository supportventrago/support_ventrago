package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.calendar.CalendarModel;

public interface CalendarServiceClient {
    CalendarModel getCalendar(int monthsBeforeToday, int monthsAfterToday, int pageIndex, int sizePage);
}
