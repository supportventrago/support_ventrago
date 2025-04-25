package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.model.balance.BalanceProvider;

import java.util.List;

public interface BalanceService {
    List<BalanceDto> getBalance(BalanceProvider balanceProvider);
}
