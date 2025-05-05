package ru.egartech.balancepredictionservice.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;
import ru.egartech.balancepredictionservice.service.ProductionCalendarService;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulerService {

    private final BalancePredictionService balancePredictionService;
    private final ProductionCalendarService productionCalendarService;

//    @Scheduled(cron = "-")
//    @Scheduled(fixedDelay = 1000000)
    @Scheduled(cron = "${application.scheduler.alfa.check-balance-job}")
    @SchedulerLock(name = "checkBalanceAlfaJob",
            lockAtLeastFor = "${application.scheduler.alfa.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.alfa.lock-at-most-for}")
    public void checkBalanceAlfaJob() {
        log.debug("Джоба проверки баланса в Альфа-Банке стартонула");
        balancePredictionService.balancePrediction(BalanceProvider.ALFA_BANK);
        log.debug("Джоба проверки баланса в Альфа-Банке закончила работу");
    }

//    @Scheduled(cron = "-")
//    @Scheduled(fixedDelay = 1000000)
    @Scheduled(cron = "${application.scheduler.nanduq.check-balance-job}")
    @SchedulerLock(name = "checkBalanceNanduqJob",
            lockAtLeastFor = "${application.scheduler.nanduq.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.nanduq.lock-at-most-for}")
    public void checkBalanceNanduqJob() {
        log.debug("Джоба проверки баланса в NanduQ-Банке стартонула");
        balancePredictionService.balancePrediction(BalanceProvider.NANDUQ_BANK);
        log.debug("Джоба проверки баланса в NanduQ-Банке закончила работу");
    }

    @Scheduled(cron = "${application.scheduler.production-calendar.fill-next-year-job}")
    @SchedulerLock(name = "fillProductionCalendarJob",
            lockAtLeastFor = "${application.scheduler.production-calendar.lock-at-least-for}",
            lockAtMostFor = "${application.scheduler.production-calendar.lock-at-most-for}")
    public void fillProductionCalendarJob() {
        log.debug("Джоба заполнения производственного календаря стартонула");
        productionCalendarService.fillCalendarFromNextYear();
        log.debug("Джоба заполнения производственного календаря закончила работу");
    }

    @Scheduled(initialDelay = 0)
    @SchedulerLock(name = "fillProductionCalendarFromCurrentYearJob",
            lockAtLeastFor = "PT3M",
            lockAtMostFor = "PT5M")
    public void fillProductionCalendarFromCurrentYearJob() {
        log.debug("Разовая джоба заполнения производственного календаря за текущий год стартонула");
        productionCalendarService.fillCalendarFromCurrentYear();
        log.debug("Разовая джоба заполнения производственного календаря за текущий год закончила работу");
    }

}
