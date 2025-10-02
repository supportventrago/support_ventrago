package ru.egartech.balancepredictionservice.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.egartech.balancepredictionservice.service.SchedulerTaskService;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulerService {

    private final SchedulerTaskService schedulerTaskService;

    @Scheduled(cron = "${application.scheduler.alfa.balance.predict-balance-job}")
    @SchedulerLock(name = "fillOldTransactionAlfaJobAndCheckBalanceAlfaJob",
            lockAtLeastFor = "${application.scheduler.alfa.balance.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.alfa.balance.lock-at-most-for}")
    public void checkBalanceAlfaJob() {
        schedulerTaskService.checkBalanceAlfaJob();
    }

    @Scheduled(cron = "${application.scheduler.production-calendar.fill-next-year-job}")
    @SchedulerLock(name = "fillProductionCalendarJob",
            lockAtLeastFor = "${application.scheduler.production-calendar.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.production-calendar.lock-at-most-for}")
    public void fillProductionCalendarJob() {
        schedulerTaskService.fillProductionCalendarJob();
    }

    @Scheduled(initialDelay = 0)
    @SchedulerLock(name = "fillProductionCalendarFromCurrentYearJob",
            lockAtMostFor = "PT5M")
    public void fillProductionCalendarFromCurrentYearJob() {
        schedulerTaskService.fillProductionCalendarFromCurrentYearJob();
    }

    @Scheduled(cron = "${application.scheduler.alfa.transaction.get-transaction-job}")
    @SchedulerLock(name = "getPeriodicalTransactionAlfaJob",
            lockAtLeastFor = "${application.scheduler.alfa.transaction.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.alfa.transaction.lock-at-most-for}")
    public void getPeriodicalTransactionAlfaJob() {
        schedulerTaskService.getPeriodicalTransactionAlfaJob();
    }

    @Scheduled(initialDelay = 0)
    @SchedulerLock(name = "fillOldTransactionAlfaJobAndCheckBalanceAlfaJob",
            lockAtMostFor = "PT10M")
    public void fillOldTransactionAlfaJob() {
        schedulerTaskService.fillOldTransactionAlfaJob();
    }

    @Scheduled(cron = "${application.scheduler.alfa.transfer.check-transfer-status-job}")
    @SchedulerLock(name = "checkTransferStatusAlfaJob",
            lockAtLeastFor = "${application.scheduler.alfa.transfer.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.alfa.transfer.lock-at-most-for}")
    public void checkTransferStatusAlfaJob() {
        schedulerTaskService.checkTransferStatusAlfaJob();
    }

    @Scheduled(initialDelay = 0)
    @SchedulerLock(name = "startService",
            lockAtMostFor = "PT10S")
    public void startServiceJob() {
        schedulerTaskService.startServiceJob();
    }

}
