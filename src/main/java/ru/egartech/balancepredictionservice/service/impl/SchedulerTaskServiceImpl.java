package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.SchedulerType;
import ru.egartech.balancepredictionservice.exception.SchedulerException;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;
import ru.egartech.balancepredictionservice.service.BankIntegrationService;
import ru.egartech.balancepredictionservice.service.ProductionCalendarService;
import ru.egartech.balancepredictionservice.service.SchedulerTaskService;
import ru.egartech.balancepredictionservice.service.SchedulerUtilService;
import ru.egartech.balancepredictionservice.service.TransactionService;
import ru.egartech.balancepredictionservice.utils.CustomMetricRegistry;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerTaskServiceImpl implements SchedulerTaskService {

    @Value("${application.scheduler.alfa.balance.predict-balance-job}")
    private String cronPredictionBalanceAlfaScheduler;
    @Value("${application.scheduler.production-calendar.fill-next-year-job}")
    private String cronFillProductionCalendarScheduler;
    @Value("${application.scheduler.alfa.transaction.get-transaction-job}")
    private String cronFillHistoryTransactionAlfaScheduler;
    @Value("${application.scheduler.alfa.transfer.check-transfer-status-job}")
    private String cronFillTransferStatusAlfaScheduler;

    private final BalancePredictionService balancePredictionService;
    private final TransactionService transactionService;
    private final ProductionCalendarService productionCalendarService;
    private final BankIntegrationService bankIntegrationService;
    private final CustomMetricRegistry metricRegistry;
    private final SchedulerUtilService schedulerUtilService;

    @Override
    public void checkBalanceAlfaJob() {
        log.info("Джоба проверки баланса в Альфа-Банке стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.PREDICTION_BALANCE_ALFA);
        try {
            balancePredictionService.balancePredictionWithSendAccountReplenishment(BalanceProvider.ALFA_BANK);
            metricRegistry.setStatusScheduler(SchedulerType.PREDICTION_BALANCE_ALFA, true);
        } catch (Exception e) {
            metricRegistry.setStatusScheduler(SchedulerType.PREDICTION_BALANCE_ALFA, false);
            throw new SchedulerException(SchedulerType.PREDICTION_BALANCE_ALFA, e);
        }
        log.info("Джоба проверки баланса в Альфа-Банке закончила работу");
    }

    @Override
    public void fillProductionCalendarJob() {
        log.info("Джоба заполнения производственного календаря стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR);
        try {
            productionCalendarService.fillCalendarFromNextYear();
            metricRegistry.setStatusScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR, true);
        } catch (Exception e) {
            metricRegistry.setStatusScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR, false);
            throw new SchedulerException(SchedulerType.FILL_PRODUCTION_CALENDAR, e);
        }
        log.info("Джоба заполнения производственного календаря закончила работу");
    }

    @Override
    public void fillProductionCalendarFromCurrentYearJob() {
        log.info("Разовая джоба заполнения производственного календаря за текущий год стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR);
        try {
            productionCalendarService.fillCalendarFromCurrentYear();
            metricRegistry.setStatusScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR, true);
        } catch (Exception e) {
            metricRegistry.setStatusScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR, false);
            throw new SchedulerException(SchedulerType.FILL_PRODUCTION_CALENDAR, e);
        }
        log.info("Разовая джоба заполнения производственного календаря за текущий год закончила работу");
    }

    @Override
    public void getPeriodicalTransactionAlfaJob() {
        log.info("Джоба получения последних транзакций отработанных по счету в Альфа-Банке стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA);
        try {
            Thread.sleep(Duration.ofSeconds(90));
            transactionService.getWriteOffTransactionFromExternalService(BalanceProvider.ALFA_BANK);
            metricRegistry.setStatusScheduler(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA, true);
        } catch (Exception e) {
            metricRegistry.setStatusScheduler(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA, false);
            throw new SchedulerException(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA, e);
        }
        log.info("Джоба получения последних транзакций отработанных по счету в Альфа-Банке закончила работу");
    }

    @Override
    public void fillOldTransactionAlfaJob() {
        log.info("Разовая джоба заполнения транзакций за предыдущий период стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA);
        try {
            transactionService.fillWriteOffTransactionFromExternalService(BalanceProvider.ALFA_BANK);
            metricRegistry.setStatusScheduler(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA, true);
        } catch (Exception e) {
            metricRegistry.setStatusScheduler(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA, false);
            throw new SchedulerException(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA, e);
        }
        log.info("Разовая джоба заполнения транзакций за предыдущий период закончила работу");
    }

    @Override
    public void checkTransferStatusAlfaJob() {
        log.info("Джоба проверки статуса проведения платежей в Альфа банке стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.FILL_TRANSFER_STATUS_ALFA);
        try {
            bankIntegrationService.checkTransferStatus(BalanceProvider.ALFA_BANK);
            metricRegistry.setStatusScheduler(SchedulerType.FILL_TRANSFER_STATUS_ALFA, true);
        } catch (Exception e) {
            metricRegistry.setStatusScheduler(SchedulerType.FILL_TRANSFER_STATUS_ALFA, false);
            throw new SchedulerException(SchedulerType.FILL_TRANSFER_STATUS_ALFA, e);
        }
        log.info("Джоба проверки статуса проведения платежей в Альфа банке закончила работу");
    }

    @Override
    public void startServiceJob() {
        log.info("Разовая системная джоба при старте сервиса стартонула");

        long intervalInSeconds;

        intervalInSeconds = schedulerUtilService.getDurationByCron(cronPredictionBalanceAlfaScheduler).toSeconds();
        metricRegistry.setIntervalScheduler(SchedulerType.PREDICTION_BALANCE_ALFA, intervalInSeconds);
        log.info("Крон прогнозирования баланса счета Альфа банка: {} продолжительность: {} сек.", cronPredictionBalanceAlfaScheduler, intervalInSeconds);

        intervalInSeconds = schedulerUtilService.getDurationByCron(cronFillProductionCalendarScheduler).toSeconds();
        metricRegistry.setIntervalScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR, intervalInSeconds);
        log.info("Крон заполнения производственного календаря: {} продолжительность: {} сек.", cronFillProductionCalendarScheduler, intervalInSeconds);

        intervalInSeconds = schedulerUtilService.getDurationByCron(cronFillHistoryTransactionAlfaScheduler).toSeconds();
        metricRegistry.setIntervalScheduler(SchedulerType.FILL_HISTORY_TRANSACTION_ALFA, intervalInSeconds);
        log.info("Крон получения исторических транзакций списания со счета Альфа банка: {} продолжительность: {} сек.", cronFillHistoryTransactionAlfaScheduler, intervalInSeconds);

        intervalInSeconds = schedulerUtilService.getDurationByCron(cronFillTransferStatusAlfaScheduler).toSeconds();
        metricRegistry.setIntervalScheduler(SchedulerType.FILL_TRANSFER_STATUS_ALFA, intervalInSeconds);
        log.info("Крон получения статуса трансфера (перевода) со счета на счет в Альфа банке: {} продолжительность: {} сек.", cronFillTransferStatusAlfaScheduler, intervalInSeconds);

        log.info("Разовая системная джоба при старте сервиса закончила работу");
    }
}
