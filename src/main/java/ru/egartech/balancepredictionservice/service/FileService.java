package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис работы с данными в файловой системе
 */
public interface FileService {

    /**
     * Запись метрик баланса в csv файл в файловую систему
     * заголовок csv файла Time,Value,RiskCoefficient
     *
     * @param balanceList список метрик баланса для записи в csv файл
     * @return наименование файла с расширением *.csv, в который были записаны метрики баланса
     */
    String writeToCsvFileBalanceList(List<BalanceMetricDto> balanceList);

    /**
     * Запись метрик интервала прогнозирования баланса в csv файл в файловую систему
     * (интервал прогнозирования баланса - временной диапазон от даты последней метрики баланса до целевой даты прогноза,
     * шаг прогнозных метрик равен шагу метрик баланса)
     * заголовок файла csv Time,RiskCoefficient
     *
     * @param calendarList список дней календаря, на который будет осуществляться прогнозирование баланса
     * @param startPredictionInterval временная метка начала интервала прогнозирования баланса
     *                                (рассчитывается как время последней метрики баланса + шаг метрик баланса)
     * @return наименование файла с расширением *.csv, в который были записаны метрики интервала прогнозирования баланса
     */
    String writeToCsvFilePredictionCalendarList(List<ProductionCalendarDto> calendarList, LocalDateTime startPredictionInterval);
}
