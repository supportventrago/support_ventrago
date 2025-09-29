package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

public interface BankIntegrationService {

    /**
     * Метод создания платежа (перевода) денежных средств с одного счета на другой
     *
     * @param balanceDto объект с информацией о переводе
     */
    void createTransfer(BalanceDto balanceDto);

    /**
     * Метод проверки статуса проведения платежей (переводов)
     *
     * @param balanceProvider - енам банка, в котором необходимо проверить статусы платежей
     */
    void checkTransferStatus(BalanceProvider balanceProvider);
}
