package ru.egartech.balancepredictionservice.service;

public interface ProductionCalendarService {
    long getCountHoursToWorkDay();
    void fillCalendarFromNextYear();
    void fillCalendarFromCurrentYear();
}
