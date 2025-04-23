package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.balance.BalanceDataResponseModel;

import java.time.LocalDate;

public interface BalanceServiceClient {
    BalanceDataResponseModel getBalanceRange(LocalDate start, LocalDate end, int step, int pageIndex, int sizePage);
}
