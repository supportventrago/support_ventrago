package ru.egartech.balancepredictionservice.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;
import ru.egartech.balancepredictionservice.service.BankIntegrationService;
import ru.egartech.balancepredictionservice.service.ProductionCalendarService;
import ru.egartech.balancepredictionservice.service.TransactionService;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulerService {

    private final BalancePredictionService balancePredictionService;
    private final TransactionService transactionService;
    private final ProductionCalendarService productionCalendarService;
    private final BankIntegrationService bankIntegrationService;

    @Scheduled(cron = "${application.scheduler.alfa.balance.predict-balance-job}")
    @SchedulerLock(name = "fillOldTransactionAlfaJobAndCheckBalanceAlfaJob",
            lockAtLeastFor = "${application.scheduler.alfa.balance.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.alfa.balance.lock-at-most-for}")
    public void checkBalanceAlfaJob() {
        log.info("Джоба проверки баланса в Альфа-Банке стартонула");
        balancePredictionService.balancePredictionWithSendAccountReplenishment(BalanceProvider.ALFA_BANK);
        log.info("Джоба проверки баланса в Альфа-Банке закончила работу");
    }

    @Scheduled(cron = "${application.scheduler.production-calendar.fill-next-year-job}")
    @SchedulerLock(name = "fillProductionCalendarJob",
            lockAtLeastFor = "${application.scheduler.production-calendar.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.production-calendar.lock-at-most-for}")
    public void fillProductionCalendarJob() {
        log.info("Джоба заполнения производственного календаря стартонула");
        productionCalendarService.fillCalendarFromNextYear();
        log.info("Джоба заполнения производственного календаря закончила работу");
    }

    @Scheduled(initialDelay = 0)
    @SchedulerLock(name = "fillProductionCalendarFromCurrentYearJob",
            lockAtMostFor = "PT5M")
    public void fillProductionCalendarFromCurrentYearJob() {
        log.info("Разовая джоба заполнения производственного календаря за текущий год стартонула");
        productionCalendarService.fillCalendarFromCurrentYear();
        log.info("Разовая джоба заполнения производственного календаря за текущий год закончила работу");
    }

    @Scheduled(cron = "${application.scheduler.alfa.transaction.get-transaction-job}")
    @SchedulerLock(name = "getPeriodicalTransactionAlfaJob",
            lockAtLeastFor = "${application.scheduler.alfa.transaction.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.alfa.transaction.lock-at-most-for}")
    public void getPeriodicalTransactionAlfaJob() {
        log.info("Джоба получения последних транзакций отработанных по счету в Альфа-Банке стартонула");
        transactionService.getWriteOffTransactionFromExternalService(BalanceProvider.ALFA_BANK);
        log.info("Джоба получения последних транзакций отработанных по счету в Альфа-Банке закончила работу");
    }

    @Scheduled(initialDelay = 0)
    @SchedulerLock(name = "fillOldTransactionAlfaJobAndCheckBalanceAlfaJob",
            lockAtMostFor = "PT10M")
    public void fillOldTransactionAlfaJob() {
        log.info("Разовая джоба заполнения транзакций за предыдущий период стартонула");
        transactionService.fillWriteOffTransactionFromExternalService(BalanceProvider.ALFA_BANK);
        log.info("Разовая джоба заполнения транзакций за предыдущий период закончила работу");
    }

    @Scheduled(cron = "${application.scheduler.alfa.transfer.check-transfer-status-job}")
    @SchedulerLock(name = "checkTransferStatusAlfaJob",
            lockAtLeastFor = "${application.scheduler.alfa.transfer.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.alfa.transfer.lock-at-most-for}")
    public void checkTransferStatusAlfaJob() {
        log.info("Разовая джоба проверки статуса проведения платежей стартонула");
        bankIntegrationService.checkTransferStatus(BalanceProvider.ALFA_BANK);
        log.info("Разовая джоба проверки статуса проведения платежей закончила работу");
    }

}
