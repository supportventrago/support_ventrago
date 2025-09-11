package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.model.balance.CurrentBalanceModel;
import ru.egartech.balancepredictionservice.model.balance.WriteOffDataResponseModel;

import java.time.LocalDateTime;

public interface BalanceServiceClient {

    WriteOffDataResponseModel getWriteOffTransaction(BalanceProvider balanceProvider,
                                                     LocalDateTime start,
                                                     LocalDateTime end,
                                                     int pageIndex,
                                                     int sizePage);

    CurrentBalanceModel getCurrentBalance(BalanceProvider balanceProvider);

}
