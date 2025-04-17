package ru.egartech.balancepredictionservice.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulerService {

    private final BalancePredictionService balancePredictionService;

//    @Scheduled(cron = "-")
//    @Scheduled(fixedDelay = 1000000)
    @Scheduled(cron = "${application.scheduler.check-balance-job}")
    public void checkBalanceJob() {
        log.debug("Джоба проверки баланса стартонула");
        balancePredictionService.balancePrediction();
        log.debug("Джоба проверки баланса закончила работу");
    }
}
