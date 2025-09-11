package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;

public interface BankIntegrationService {
    void sendAccountReplenishment(BalanceDto balanceDto);
}
