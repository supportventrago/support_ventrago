package ru.egartech.balancepredictionservice.service;

import org.springframework.lang.Nullable;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.model.web.BalanceResponseModel;

import java.time.LocalDateTime;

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
}
