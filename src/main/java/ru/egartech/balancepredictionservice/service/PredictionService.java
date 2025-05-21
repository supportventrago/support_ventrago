package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис прогнозирования баланса
 */
public interface PredictionService {

    /**
     * Метод создания прогноза баланса,
     * (расчетная модель строиться python скриптом на основании переданных метрик и формирует прогноз на указанный временной интервал
     * метод формирует данные для построения прогноза и вызывает консольную команду для запуска python скрипта)
     *
     * @param balanceDtos список метрик баланса для прогноза
     * @param productionCalendarDtoList список календарных дат с рисками для построения прогноза
     *                                  (расчет будет выполнен на последнюю дату списка)
     * @param startPredictionInterval временная метка начала интервала прогнозирования
     *                                 (рассчитывается как время последней метрики баланса + шаг метрик баланса)
     * @return объект с прогнозными данными баланса, полученный после парсинга данных от python скрипта
     */
    BalanceDto createPrediction(List<BalanceMetricDto> balanceDtos,
                                List<ProductionCalendarDto> productionCalendarDtoList,
                                LocalDateTime startPredictionInterval);
}
