package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.PredictDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

/**
 * Сервис обработки данных по балансам
 */
public interface BalanceService {

    /**
     * Метод получения текущего состояния баланса счета
     *
     * @param balanceProvider енам счета для получения текущего состояния баланса
     * @return сумма на счете в копейках
     */
    Long getCurrentBalanceFromExternalService(BalanceProvider balanceProvider);

    /**
     * Метод сохранения прогноза баланса в БД
     * @param balanceDto объект прогноза баланса для сохранения в БД
     */
    void saveBalance(BalanceDto balanceDto);

    /**
     * Метод подсчета суммы пополнения баланса
     *
     * @param balanceProvider енам счета по которому будет проводиться анализ
     * @param currentBalance текущее сумма на счета (согласно полученных метрик от сервиса балансов)
     * @param predict (объект с сырыми значениями прогноза от python скрипта)
     * @return объект с данными о прогнозируемом балансе и пополнении
     */
    BalanceDto calculateBalance(BalanceProvider balanceProvider, long currentBalance, PredictDto predict);
}
