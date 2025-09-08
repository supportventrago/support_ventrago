package ru.egartech.balancepredictionservice.service;

import org.springframework.lang.Nullable;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.TransactionDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис обработки данных по транзакциям
 */
public interface TransactionService {

    /**
     * Метод получения транзакций списаний со счета из внешнего сервиса
     * и сохранение их в БД
     *
     * @param balanceProvider енам счета с которого будут получены транзакции списания
     */
    void getWriteOffTransactionFromExternalService(BalanceProvider balanceProvider);

    /**
     * Метод сохранения списка транзакций баланса в БД
     *
     * @param transactionDtoList список объектов транзакций баланса для сохранения в БД
     */
    void saveTransactionList(List<TransactionDto> transactionDtoList);

    /**
     * Метод получения агрегированных по шагу транзакций списания из БД
     *
     * @param balanceProvider                енам счета
     * @param startIntervalForGetTransaction начало интервала метрик для обучения модели (используется для теста)
     * @param endIntervalForGetTransaction   окончание интервала метрик для обучения модели (используется для теста)
     * @return список агрегированных транзакций в формате универсальных метрик
     */
    List<BalanceMetricDto> getAggregatedWriteOffMetricList(BalanceProvider balanceProvider,
                                                           @Nullable LocalDateTime startIntervalForGetTransaction,
                                                           @Nullable LocalDateTime endIntervalForGetTransaction);
}
