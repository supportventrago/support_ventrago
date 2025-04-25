package ru.egartech.balancepredictionservice.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.egartech.balancepredictionservice.model.balance.BalanceProvider;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulerService {

    private final BalancePredictionService balancePredictionService;

//    @Scheduled(cron = "-")
//    @Scheduled(fixedDelay = 1000000)
    @Scheduled(cron = "${application.scheduler.check-balance-alfa-job}")
    public void checkBalanceAlfaJob() {
        log.debug("Джоба проверки баланса в Альфа-Банке стартонула");
        balancePredictionService.balancePrediction(BalanceProvider.ALFA_BANK);
        log.debug("Джоба проверки баланса в Альфа-Банке закончила работу");
    }

//    @Scheduled(cron = "-")
//    @Scheduled(fixedDelay = 1000000)
    @Scheduled(cron = "${application.scheduler.check-balance-nanduq-job}")
    public void checkBalanceNanduqJob() {
        log.debug("Джоба проверки баланса в NanduQ-Банке стартонула");
        balancePredictionService.balancePrediction(BalanceProvider.NANDUQ_BANK);
        log.debug("Джоба проверки баланса в NanduQ-Банке закончила работу");
    }
}
