package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.balance.BalanceDataResponseModel;
import ru.egartech.balancepredictionservice.model.balance.BalanceProvider;

import java.time.LocalDate;

public interface BalanceServiceClient {
    BalanceDataResponseModel getBalanceRange(BalanceProvider balanceProvider,
                                             LocalDate start,
                                             LocalDate end,
                                             int step,
                                             int pageIndex,
                                             int sizePage);
}
