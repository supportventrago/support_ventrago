package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.model.web.BalanceResponseModel;

public interface BalancePredictionService {

    /**
     * Метод прогнозирования пополнения баланса с последующей отправкой уведомлений
     *
     * @param balanceProvider енам счета для прогнозирования баланса
     */
    void balancePredictionWithSendNotification(BalanceProvider balanceProvider);

    /**
     * Основной метод бизнес логики расчета прогноза баланса
     *
     * @param balanceProvider енам счета для прогнозирования баланса
     * @return объект прогнозируемого пополнения баланса
     */
    BalanceDto balancePrediction(BalanceProvider balanceProvider);

    /**
     * Метод прогнозирования пополнения баланса для веб слоя
     *
     * @param balanceProvider енам счета для прогнозирования баланса
     * @return объект прогнозируемого пополнения баланса
     */
    BalanceResponseModel balancePredictionWeb(BalanceProvider balanceProvider);
}
