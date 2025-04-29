package ru.egartech.balancepredictionservice.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulerService {

    private final BalancePredictionService balancePredictionService;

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
}
