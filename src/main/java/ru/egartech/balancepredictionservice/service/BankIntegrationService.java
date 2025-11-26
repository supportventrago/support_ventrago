package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.math.BigDecimal;
import java.util.UUID;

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

    /**
     *  Метод для тестирования интеграции с альфа-банком
     *  Не рекомендован к использованию, реализован только для теста по просьбе заказчика
     *
     * @param amount сумма перевода
     */
    @Deprecated
    String testTransferIntegrationCreateTransfer(BigDecimal amount);

    /**
     *  Метод для тестирования интеграции с альфа-банком
     *  Не рекомендован к использованию, реализован только для теста по просьбе заказчика
     *
     * @param transferId идентификатор трансфера
     */
    @Deprecated
    String testTransferIntegrationGetStatus(UUID transferId);
}
