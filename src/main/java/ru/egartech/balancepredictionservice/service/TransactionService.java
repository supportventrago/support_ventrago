package ru.egartech.balancepredictionservice.service;

import org.springframework.lang.Nullable;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.IntervalForGetTransactionDto;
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
     * @param startDate начало периода получения транзакций, не обязательный параметр,
     *                 дефолтное значение при отсутствии - текущее время минус интервал шедулера получения транзакций
     * @param endDate окончание периода получения транзакций, не обязательный параметр,
     *               дефолтное значение при отсутствии - текущее время
     */
    void getWriteOffTransactionFromExternalService(BalanceProvider balanceProvider,
                                                   LocalDateTime startDate,
                                                   LocalDateTime endDate);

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
    void saveTransactionList(List<TransactionDto> transactionDtoList, BalanceProvider balanceProvider);

    /**
     * Метод получения агрегированных по шагу транзакций списания из БД
     *
     * @param balanceProvider                енам счета
     * @param startIntervalForGetTransaction начало интервала метрик для обучения модели (используется для теста)
     * @param endIntervalForGetTransaction   окончание интервала метрик для обучения модели (используется для теста)
     * @return список агрегированных транзакций в формате универсальных метрик
     */
    List<BalanceMetricDto> getAggregatedWriteOffMetricList(BalanceProvider balanceProvider,
                                                           LocalDateTime startIntervalForGetTransaction,
                                                           LocalDateTime endIntervalForGetTransaction);

    /**
     * Метод стартового заполнения БД транзакциями из внешнего сервиса
     *
     * @param balanceProvider енам счета
     */
    void fillWriteOffTransactionFromExternalService(BalanceProvider balanceProvider);

    /**
     * Метод корректировки (проверки на null) начальной и конечной дат интервала для выборки транзакций из БД для обучения модели
     *
     * @param startIntervalForGetTransaction начальная дата интервала (возможен null)
     * @param endIntervalForGetTransaction конечная дата интервала (не должно быть null)
     * @return объект с откорректированными датами интервала
     */
    IntervalForGetTransactionDto correctingIntervalForGetTransaction(@Nullable LocalDateTime startIntervalForGetTransaction,
                                                                     @Nullable LocalDateTime endIntervalForGetTransaction);

}
