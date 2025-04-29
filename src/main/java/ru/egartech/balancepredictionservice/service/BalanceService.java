package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.util.List;

public interface BalanceService {
    List<BalanceMetricDto> getBalanceMetricsFromExternalService(BalanceProvider balanceProvider);
    BalanceDto getLastBalance(BalanceProvider balanceProvider);
    void saveBalance(BalanceDto balanceDto);

    boolean isBalanceReplenishedOrIsNewBalance(BalanceProvider balanceProvider, List<BalanceMetricDto> balanceMetrics);
}
