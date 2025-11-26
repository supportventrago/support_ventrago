package ru.egartech.balancepredictionservice.service;

import org.springframework.lang.Nullable;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.model.web.BalanceResponseModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface BalancePredictionService {

    /**
     * Метод прогнозирования пополнения баланса с последующим автоматическим пополнением через интеграцию с банком
     *
     * @param balanceProvider енам счета для прогнозирования баланса
     */
    void balancePredictionWithSendAccountReplenishment(BalanceProvider balanceProvider);

    /**
     * Метод прогнозирования пополнения баланса для веб слоя
     *
     * @param balanceProvider                енам счета для прогнозирования баланса
     * @param startIntervalForGetTransaction начало интервала метрик для обучения модели (используется для теста)
     * @param endIntervalForGetTransaction   окончание интервала метрик для обучения модели (используется для теста)
     * @return объект прогнозируемого пополнения баланса
     */
    BalanceResponseModel balancePredictionWeb(BalanceProvider balanceProvider,
                                              @Nullable LocalDateTime startIntervalForGetTransaction,
                                              @Nullable LocalDateTime endIntervalForGetTransaction);

    /**
     *  Метод для тестирования интеграции с альфа-банком
     *  Не рекомендован к использованию, реализован только для теста по просьбе заказчика
     *
     * @param amount сумма перевода
     */
    @Deprecated
    String testTransferIntegration(@Nullable BigDecimal amount, @Nullable UUID transferId);
}
