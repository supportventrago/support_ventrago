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
        metricRegistry.setStartTimeScheduler(SchedulerType.CHECK_BALANCE_ALFA_JOB);
        boolean isSuccessfully = false;
        try {
            balancePredictionService.balancePredictionWithSendAccountReplenishment(BalanceProvider.ALFA_BANK);
            isSuccessfully = true;
        } catch (Exception e) {
            throw new SchedulerException(SchedulerType.CHECK_BALANCE_ALFA_JOB, e);
        } finally {
            metricRegistry.setStatusScheduler(SchedulerType.CHECK_BALANCE_ALFA_JOB, isSuccessfully);
            metricRegistry.setEndTimeScheduler(SchedulerType.CHECK_BALANCE_ALFA_JOB);
        }
        log.info("Джоба проверки баланса в Альфа-Банке закончила работу");
    }

    @Override
    public void fillProductionCalendarJob() {
        log.info("Джоба заполнения производственного календаря стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR_JOB);
        boolean isSuccessfully = false;
        try {
            productionCalendarService.fillCalendarFromNextYear();
            isSuccessfully = true;
        } catch (Exception e) {
            throw new SchedulerException(SchedulerType.FILL_PRODUCTION_CALENDAR_JOB, e);
        } finally {
            metricRegistry.setStatusScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR_JOB, isSuccessfully);
            metricRegistry.setEndTimeScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR_JOB);
        }
        log.info("Джоба заполнения производственного календаря закончила работу");
    }

    @Override
    public void fillProductionCalendarFromCurrentYearJob() {
        log.info("Разовая джоба заполнения производственного календаря за текущий год стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB);
        boolean isSuccessfully = false;
        try {
            productionCalendarService.fillCalendarFromCurrentYear();
            isSuccessfully = true;
        } catch (Exception e) {
            throw new SchedulerException(SchedulerType.FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB, e);
        } finally {
            metricRegistry.setStatusScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB, isSuccessfully);
            metricRegistry.setEndTimeScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB);
        }
        log.info("Разовая джоба заполнения производственного календаря за текущий год закончила работу");
    }

    @Override
    public void getPeriodicalTransactionAlfaJob() {
        log.info("Джоба получения последних транзакций отработанных по счету в Альфа-Банке стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.GET_PERIODICAL_TRANSACTION_ALFA_JOB);
        boolean isSuccessfully = false;
        try {
            transactionService.getWriteOffTransactionFromExternalService(BalanceProvider.ALFA_BANK);
            isSuccessfully = true;
        } catch (Exception e) {
            throw new SchedulerException(SchedulerType.GET_PERIODICAL_TRANSACTION_ALFA_JOB, e);
        } finally {
            metricRegistry.setStatusScheduler(SchedulerType.GET_PERIODICAL_TRANSACTION_ALFA_JOB, isSuccessfully);
            metricRegistry.setEndTimeScheduler(SchedulerType.GET_PERIODICAL_TRANSACTION_ALFA_JOB);
        }
        log.info("Джоба получения последних транзакций отработанных по счету в Альфа-Банке закончила работу");
    }

    @Override
    public void fillOldTransactionAlfaJob() {
        log.info("Разовая джоба заполнения транзакций за предыдущий период стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.FILL_OLD_TRANSACTION_ALFA_JOB);
        boolean isSuccessfully = false;
        try {
            transactionService.fillWriteOffTransactionFromExternalService(BalanceProvider.ALFA_BANK);
            isSuccessfully = true;
        } catch (Exception e) {
            throw new SchedulerException(SchedulerType.FILL_OLD_TRANSACTION_ALFA_JOB, e);
        } finally {
            metricRegistry.setStatusScheduler(SchedulerType.FILL_OLD_TRANSACTION_ALFA_JOB, isSuccessfully);
            metricRegistry.setEndTimeScheduler(SchedulerType.FILL_OLD_TRANSACTION_ALFA_JOB);
        }
        log.info("Разовая джоба заполнения транзакций за предыдущий период закончила работу");
    }

    @Override
    public void checkTransferStatusAlfaJob() {
        log.info("Джоба проверки статуса проведения платежей в Альфа банке стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.CHECK_TRANSFER_STATUS_ALFA_JOB);
        boolean isSuccessfully = false;
        try {
            bankIntegrationService.checkTransferStatus(BalanceProvider.ALFA_BANK);
            isSuccessfully = true;
        } catch (Exception e) {
            throw new SchedulerException(SchedulerType.CHECK_TRANSFER_STATUS_ALFA_JOB, e);
        } finally {
            metricRegistry.setStatusScheduler(SchedulerType.CHECK_TRANSFER_STATUS_ALFA_JOB, isSuccessfully);
            metricRegistry.setEndTimeScheduler(SchedulerType.CHECK_TRANSFER_STATUS_ALFA_JOB);
        }
        log.info("Джоба проверки статуса проведения платежей в Альфа банке закончила работу");
    }

    @Override
    public void startServiceJob() {
        log.info("Разовая системная джоба при старте сервиса стартонула");
        metricRegistry.setStartTimeScheduler(SchedulerType.START_SERVICE_JOB);
        boolean isSuccessfully = false;
        try {
            long intervalInSeconds;

            intervalInSeconds = schedulerUtilService.getDurationByCron(cronPredictionBalanceAlfaScheduler).toSeconds();
            metricRegistry.setIntervalScheduler(SchedulerType.CHECK_BALANCE_ALFA_JOB, intervalInSeconds);
            log.info("Крон прогнозирования баланса счета Альфа банка: {} продолжительность: {} сек.",
                    cronPredictionBalanceAlfaScheduler,
                    intervalInSeconds);

            intervalInSeconds = schedulerUtilService.getDurationByCron(cronFillProductionCalendarScheduler).toSeconds();
            metricRegistry.setIntervalScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR_JOB, intervalInSeconds);
            log.info("Крон заполнения производственного календаря: {} продолжительность: {} сек.",
                    cronFillProductionCalendarScheduler,
                    intervalInSeconds);

            intervalInSeconds = -1;
            metricRegistry.setIntervalScheduler(SchedulerType.FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB, intervalInSeconds);
            log.info("Крон заполнения производственного календаря на текущий год: {} продолжительность: {} сек.",
                    "-",
                    intervalInSeconds);

            intervalInSeconds = schedulerUtilService.getDurationByCron(cronFillHistoryTransactionAlfaScheduler).toSeconds();
            metricRegistry.setIntervalScheduler(SchedulerType.GET_PERIODICAL_TRANSACTION_ALFA_JOB, intervalInSeconds);
            log.info("Крон получения исторических транзакций списания со счета Альфа банка: {} продолжительность: {} сек.",
                    cronFillHistoryTransactionAlfaScheduler,
                    intervalInSeconds);

            intervalInSeconds = -1;
            metricRegistry.setIntervalScheduler(SchedulerType.FILL_OLD_TRANSACTION_ALFA_JOB, intervalInSeconds);
            log.info("Крон получения исторических транзакций списания за интервал обучения модели со счета Альфа банка: {} продолжительность: {} сек.",
                    "-",
                    intervalInSeconds);

            intervalInSeconds = schedulerUtilService.getDurationByCron(cronFillTransferStatusAlfaScheduler).toSeconds();
            metricRegistry.setIntervalScheduler(SchedulerType.CHECK_TRANSFER_STATUS_ALFA_JOB, intervalInSeconds);
            log.info("Крон получения статуса трансфера (перевода) со счета на счет в Альфа банке: {} продолжительность: {} сек.",
                    cronFillTransferStatusAlfaScheduler,
                    intervalInSeconds);

            intervalInSeconds = -1;
            metricRegistry.setIntervalScheduler(SchedulerType.START_SERVICE_JOB, intervalInSeconds);
            log.info("Крон системной джобы при старте приложения: {} продолжительность: {} сек.",
                    "-",
                    intervalInSeconds);

            isSuccessfully = true;
        } catch (Exception e) {
            throw new SchedulerException(SchedulerType.START_SERVICE_JOB, e);
        } finally {
            metricRegistry.setStatusScheduler(SchedulerType.START_SERVICE_JOB, isSuccessfully);
            metricRegistry.setEndTimeScheduler(SchedulerType.START_SERVICE_JOB);
        }
        log.info("Разовая системная джоба при старте сервиса закончила работу");
    }
}
