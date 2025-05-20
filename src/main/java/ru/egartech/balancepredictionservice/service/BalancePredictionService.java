package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

public interface BalancePredictionService {

    /**
     * Основной метод бизнес логики расчета прогноза баланса
     *
     * @param balanceProvider енам счета для прогнозирования баланса
     */
    void balancePrediction(BalanceProvider balanceProvider);
}
