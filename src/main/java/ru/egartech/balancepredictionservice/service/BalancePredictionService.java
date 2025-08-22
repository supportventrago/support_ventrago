package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.model.web.BalanceResponseModel;

public interface BalancePredictionService {

    /**
     * Метод прогнозирования пополнения баланса с последующим автоматическим пополнением через интеграцию с банком
     *
     * @param balanceProvider енам счета для прогнозирования баланса
     */
    void balancePredictionWithSendAccountReplenishment(BalanceProvider balanceProvider);

    /**
     * Метод прогнозирования пополнения баланса для веб слоя
     *
     * @param balanceProvider енам счета для прогнозирования баланса
     * @return объект прогнозируемого пополнения баланса
     */
    BalanceResponseModel balancePredictionWeb(BalanceProvider balanceProvider);
}
