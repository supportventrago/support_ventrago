package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

public interface BalancePredictionService {
    void balancePrediction(BalanceProvider balanceProvider);
}
