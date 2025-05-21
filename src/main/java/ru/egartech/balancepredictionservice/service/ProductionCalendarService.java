package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;

import java.time.LocalDate;
import java.util.List;

/**
 * Сервис работы с календарем
 */
public interface ProductionCalendarService {

    /**
     * Метод получения списка дней календаря по интервалу дат
     *
     * @param from дата начала интервала
     * @param to дата окончания интервала
     * @return список объектов дней календаря
     */
    List<ProductionCalendarDto> getCalendarBetweenDate(LocalDate from, LocalDate to);

    /**
     * Метод получения списка дней календаря по интервалу от указанной даты до следующего рабочего дня по календарю
     *
     * @param startPredictionInterval дата начала интервала (в контексте использования дата начала интервала прогнозирования)
     * @return список объектов дней календаря
     */
    List<ProductionCalendarDto> getCalendarBetweenStartAndNextWorkday(LocalDate startPredictionInterval);

    /**
     * Метод получения примерного количества часов от текущей даты до даты следующего рабочего дня по календарю
     * ("примерное" означает что расчет производится путем умножения количества дней от текущей даты до следующего рабочего дня на 24 часа)
     *
     * @return примерное количество часов до момента прогноза баланса
     */
    @Deprecated
    long getCountHoursToWorkDay();

    /**
     * Метод заполнения календаря в БД на следующий год
     * (получает данные из внешнего сервиса производственного календаря РФ)
     */
    void fillCalendarFromNextYear();

    /**
     * Метод заполнения календаря в БД на текущий год (в случае если данные не заполнены)
     * (получает данные из внешнего сервиса производственного календаря РФ)
     */
    void fillCalendarFromCurrentYear();
}
