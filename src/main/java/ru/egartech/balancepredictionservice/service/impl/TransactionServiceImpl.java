package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.egartech.balancepredictionservice.client.BalanceServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.IntervalForGetTransactionDto;
import ru.egartech.balancepredictionservice.dto.TransactionDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.entity.TransactionEntity;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.exception.RestException;
import ru.egartech.balancepredictionservice.mapper.TransactionMapper;
import ru.egartech.balancepredictionservice.model.balance.WriteOffDataResponseModel;
import ru.egartech.balancepredictionservice.repository.TransactionRepository;
import ru.egartech.balancepredictionservice.service.SchedulerUtilService;
import ru.egartech.balancepredictionservice.service.TransactionService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    @Value("${application.external-service.balance-service.count-days-for-selection}")
    private int countDays;
    @Value("${application.external-service.balance-service.step-for-selection}")
    private int step;
    @Value("${application.external-service.balance-service.pagination.start-page-index}")
    private int startPageIndex;
    @Value("${application.external-service.balance-service.pagination.size-page}")
    private int sizePage;
    @Value("${application.scheduler.alfa.transaction.get-transaction-job}")
    private String cronGetLastTransactionJob;
    @Value("${application.scheduler.alfa.balance.predict-balance-job}")
    private String cronAlfaPredictedBalanceJob;

    private final BalanceServiceClient balanceServiceClient;
    private final TransactionMapper transactionMapper;
    private final TransactionRepository transactionRepository;
    private final SchedulerUtilService schedulerUtilService;

    @Override
    @Transactional
    public void getWriteOffTransactionFromExternalService(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода getWriteOffMetricsFromExternalService(BalanceProvider balanceProvider) " +
                "сервиса TransactionServiceImpl");
        LocalDateTime endDate = schedulerUtilService.getPrevTimeFromCurrentByCron(cronGetLastTransactionJob);
        LocalDateTime startDate = transactionRepository.findLastTransaction(balanceProvider)
                .map(t -> t.getTime().truncatedTo(ChronoUnit.SECONDS).plusSeconds(1))
                .orElseThrow(() -> new BusinessException("Не найдена последняя транзакция списания со счета: " + balanceProvider));
        this.getWriteOffTransactionFromExternalService(balanceProvider, startDate, endDate, false);
        log.debug("Окончание работы метода getWriteOffMetricsFromExternalService(BalanceProvider balanceProvider) " +
                "сервиса TransactionServiceImpl");
    }

    @Override
    @Transactional
    public void saveTransactionList(List<TransactionDto> transactionDtoList, BalanceProvider balanceProvider) {
        log.debug("Начало сохранения метрик баланса в БД, баланс: {}...", transactionDtoList.stream().limit(10).toList());
        List<TransactionEntity> transactionEntityList =
                transactionMapper.mapTransactionDtoListToTransactionEntityList(transactionDtoList, balanceProvider);
        transactionRepository.saveAll(transactionEntityList);
        log.debug("Окончание сохранения метрик баланса в БД");
    }

    @Override
    public List<BalanceMetricDto> getAggregatedWriteOffMetricList(BalanceProvider balanceProvider,
                                                                  LocalDateTime startIntervalForGetTransaction,
                                                                  LocalDateTime endIntervalForGetTransaction) {
        log.debug("Начало работы метода getAggregatedWriteOffMetricList() сервиса TransactionServiceImpl");
        List<BalanceMetricDto> balanceMetricDtoList = transactionRepository.findAllByParamsWithAggregate(
                        balanceProvider.name(),
                        startIntervalForGetTransaction,
                        endIntervalForGetTransaction,
                        step)
                .stream()
                .map(transactionMapper::mapTransactionAggregateDtoToBalanceMetricDto)
                .toList();
        if (balanceMetricDtoList.isEmpty()) {
            String text = String.format("За интервал от %s до %s в БД не найдено ни одной транзакции списания со счета",
                    startIntervalForGetTransaction.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    endIntervalForGetTransaction.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            throw new BusinessException(text);
        }
        log.debug("Окончание работы метода getAggregatedWriteOffMetricList() сервиса TransactionServiceImpl");
        return balanceMetricDtoList;
    }

    @Override
    @Transactional
    public void fillWriteOffTransactionFromExternalService(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода fillWriteOffTransactionFromExternalService() сервиса TransactionServiceImpl");
        if ("-".equals(cronGetLastTransactionJob)) {
            log.info("Для периодической задачи получения транзакций в параметре окружения указан \"-\", " +
                    "что означает отключение этой задачи, " +
                    "как и задачи для разового получения транзакций при первом старте приложения");
            return;
        }
        LocalDateTime endDate = schedulerUtilService.getPrevTimeFromCurrentByCron(cronGetLastTransactionJob);
        LocalDateTime startDate = endDate.minusDays(countDays + 1);
        long countTransactions = transactionRepository.countByParams(balanceProvider, startDate, endDate);
        if (countTransactions > 0) {
            log.info("В БД найдены транзакции за период прогнозирования, стартовое заполнение транзакций не требуется");
            return;
        }
        this.getWriteOffTransactionFromExternalService(balanceProvider, startDate, endDate, true);
        log.debug("Окончание работы метода fillWriteOffTransactionFromExternalService() сервиса TransactionServiceImpl");
    }

    @Override
    public IntervalForGetTransactionDto correctingIntervalForGetTransaction(@Nullable LocalDateTime startIntervalForGetTransaction,
                                                                            @Nullable LocalDateTime endIntervalForGetTransaction) {
        log.debug("Начало работы метода correctingIntervalForGetTransaction() сервиса TransactionServiceImpl");
        log.info("Валидация начала и окончания интервала выборки данных по транзакциям списаний из БД");
        boolean isIntervalDatesNull = Objects.isNull(endIntervalForGetTransaction) &&
                Objects.isNull(startIntervalForGetTransaction);
        boolean isIntervalDatesNotNull = Objects.nonNull(startIntervalForGetTransaction) &&
                Objects.nonNull(endIntervalForGetTransaction);
        if (!(isIntervalDatesNull || isIntervalDatesNotNull)) {
            throw new RestException("Аргументы startIntervalForGetTransaction и endIntervalForGetTransaction " +
                    "либо должны передаваться оба (notNull), либо не одного (null)", HttpStatus.BAD_REQUEST);
        }
        if (isIntervalDatesNull) {
            log.info("Корректировка начала и окончания интервала выборки данных по транзакциям списаний из БД " +
                    "на дефолтные значения (оба параметра были null)");
            endIntervalForGetTransaction = schedulerUtilService.getPrevTimeFromCurrentByCron(cronAlfaPredictedBalanceJob);
            startIntervalForGetTransaction = endIntervalForGetTransaction.minusDays(countDays);
        }
        IntervalForGetTransactionDto intervalForGetTransactionDto = IntervalForGetTransactionDto.builder()
                .startIntervalForGetTransaction(startIntervalForGetTransaction)
                .endIntervalForGetTransaction(endIntervalForGetTransaction)
                .build();
        log.debug("Окончание работы метода correctingIntervalForGetTransaction() сервиса TransactionServiceImpl");
        return intervalForGetTransactionDto;
    }

    @Transactional
    public void getWriteOffTransactionFromExternalService(BalanceProvider balanceProvider,
                                                          LocalDateTime startDate,
                                                          LocalDateTime endDate,
                                                          boolean isInfiniteLoop) {
        log.debug("Начало работы метода getWriteOffTransactionFromExternalService(BalanceProvider balanceProvider, " +
                "LocalDateTime startDate, LocalDateTime endDate) сервиса TransactionServiceImpl");
        int pageIndex = startPageIndex;
        int totalPages = 1;
        while (pageIndex < totalPages) {
            WriteOffDataResponseModel writeOffDataResponseModel;
            if (isInfiniteLoop) {
                try {
                    writeOffDataResponseModel =
                            balanceServiceClient.getWriteOffTransaction(balanceProvider, startDate, endDate, pageIndex, sizePage);
                } catch (Exception e) {
                    log.error("В процессе получения транзакций из внешнего сервиса произошла ошибка: {}, " +
                                    "производится повторная попытка получения транзакций за этот же интервал. " +
                                    "Внимание! Данный запрос будет повторятся бесконечное число раз пока не получит положительный ответ.",
                            e.getMessage());
                    continue;
                }
            } else {
                writeOffDataResponseModel =
                        balanceServiceClient.getWriteOffTransaction(balanceProvider, startDate, endDate, pageIndex, sizePage);
            }
            if (!writeOffDataResponseModel.getMetricList().isEmpty()) {
                List<TransactionDto> transactionDtos =
                        transactionMapper.mapMetricModelListToTransactionDtoList(writeOffDataResponseModel.getMetricList());
                this.saveTransactionList(transactionDtos, balanceProvider);
            } else {
                log.info("Внешний сервис вернул пустой список транзакций");
            }
            totalPages = writeOffDataResponseModel.getPagination().getTotalPages();
            pageIndex++;
        }
        log.debug("Окончание работы метода getWriteOffTransactionFromExternalService(BalanceProvider balanceProvider, " +
                "LocalDateTime startDate, LocalDateTime endDate) сервиса TransactionServiceImpl");
    }

}
