package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.util.List;

/**
 * Сервис обработки данных по балансам
 */
public interface BalanceService {

    /**
     * Метод получения статистики баланса (метрик баланса) из внешнего сервиса
     *
     * @param balanceProvider енам счета для прогнозирования баланса
     * @return список метрик баланса
     */
    List<BalanceMetricDto> getBalanceMetricsFromExternalService(BalanceProvider balanceProvider);

    /**
     * Метод получения последнего сохраненного прогноза баланса по счету из БД
     * @param balanceProvider енам счета для получения последнего прогноза баланса из БД
     * @return объект прогноза баланса
     */
    @Deprecated
    BalanceDto getLastBalance(BalanceProvider balanceProvider);

    /**
     * Метод сохранения прогноза баланса в БД
     * @param balanceDto объект прогноза баланса для сохранения в БД
     */
    void saveBalance(BalanceDto balanceDto);

    /**
     * Метод определения пополнялся ли баланса счета с последнего прогноза
     * (дополнительно метод определяет проводилось ли прогнозирование баланса для этого счета или нет)
     *
     * @param balanceProvider енам счета по которому будет проводиться анализ
     * @param balanceMetrics список актуальных метрик баланса
     * @return логическое значение:
     * true - счет пополнялся с последнего прогноза или для текущего счета прогноз ни разу не выполнялся,
     * false - счет не пополнялся с последнего прогноза (предыдущие прогнозы имеются)
     */
    boolean isBalanceReplenishedOrIsNewBalance(BalanceProvider balanceProvider, List<BalanceMetricDto> balanceMetrics);
}
