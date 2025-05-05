package ru.egartech.balancepredictionservice.client;

import java.util.List;

public interface ProductionCalendarClient {
    List<Integer> getCalendarFromYear(int year);
}
