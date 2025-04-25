package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.model.balance.BalanceProvider;

public interface BalancePredictionService {
    void balancePrediction(BalanceProvider balanceProvider);
}
