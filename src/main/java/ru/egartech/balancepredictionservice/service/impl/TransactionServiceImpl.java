package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.client.BalanceServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.TransactionDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.entity.TransactionEntity;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.mapper.TransactionMapper;
import ru.egartech.balancepredictionservice.model.balance.WriteOffDataResponseModel;
import ru.egartech.balancepredictionservice.repository.TransactionRepository;
import ru.egartech.balancepredictionservice.service.TransactionService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
    @Value("${application.scheduler.transaction.get-last-transaction-job}")
    private String cronGetLastTransactionJob;

    private final BalanceServiceClient balanceServiceClient;
    private final TransactionMapper transactionMapper;
    private final TransactionRepository transactionRepository;

    @Override
    public void getWriteOffTransactionFromExternalService(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода getWriteOffMetricsFromExternalService() сервиса MetricsServiceImpl");
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusSeconds(this.getDurationFromCron(cronGetLastTransactionJob));
        int pageIndex = startPageIndex;
        int totalPages = 1;
        while (pageIndex < totalPages) {
            WriteOffDataResponseModel writeOffDataResponseModel =
                    balanceServiceClient.getWriteOffTransaction(balanceProvider, start, end, pageIndex, sizePage);
            List<TransactionDto> transactionDtos =
                    transactionMapper.mapMetricModelListToTransactionDtoList(writeOffDataResponseModel.getMetricList());
            this.saveTransactionList(transactionDtos);
            totalPages = writeOffDataResponseModel.getPagination().getTotalPages();
            pageIndex++;
        }
        log.debug("Окончание работы метода getWriteOffMetricsFromExternalService() сервиса MetricsServiceImpl");
    }

    @Override
    public void saveTransactionList(List<TransactionDto> transactionDtoList) {
        log.debug("Начало сохранения метрик баланса в БД, баланс: {}...", transactionDtoList.stream().limit(10).toList());
        // todo добавить проверку на уникальность транзакции
        List<TransactionEntity> transactionEntityList =
                transactionMapper.mapTransactionDtoListToTransactionEntityList(transactionDtoList);
        transactionRepository.saveAll(transactionEntityList);
        log.debug("Окончание сохранения метрик баланса в БД");
    }

    @Override
    public List<BalanceMetricDto> getAggregatedWriteOffMetricList(BalanceProvider balanceProvider,
                                                                  @Nullable LocalDateTime startIntervalForGetTransaction,
                                                                  @Nullable LocalDateTime endIntervalForGetTransaction) {
        log.debug("Начало работы метода getAggregatedWriteOffMetricList() сервиса MetricsServiceImpl");
        endIntervalForGetTransaction = Optional.ofNullable(endIntervalForGetTransaction)
                .orElse(LocalDateTime.now().minusSeconds(step));
        startIntervalForGetTransaction = Optional.ofNullable(startIntervalForGetTransaction)
                .orElse(endIntervalForGetTransaction.minusDays(countDays));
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
                    startIntervalForGetTransaction,
                    endIntervalForGetTransaction);
            throw new BusinessException(text);
        }
        log.debug("Начало работы метода getAggregatedWriteOffMetricList() сервиса MetricsServiceImpl");
        return balanceMetricDtoList;
    }

    private long getDurationFromCron(String cron) {
        CronExpression expression = CronExpression.parse(cron);
        LocalDateTime nextTime = expression.next(LocalDateTime.now());
        long millisDuration = Duration.between(LocalDateTime.now(), nextTime).toMillis();
        return BigDecimal.valueOf(millisDuration)
                .divide(BigDecimal.valueOf(1000), 0, RoundingMode.UP)
                .longValue();
    }
}
