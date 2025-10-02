package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.exception.CronException;
import ru.egartech.balancepredictionservice.service.SchedulerUtilService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerUtilServiceImpl implements SchedulerUtilService {

    @Override
    public Duration getDurationByCron(String cron) {
        log.debug("Начало работы метода getDurationByCron() сервиса SchedulerUtilServiceImpl");
        if ("-".equals(cron)) {
            return Duration.ZERO;
        }
        this.validationCron(cron);
        LocalDateTime currentTime = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime nextTime = this.getNextTimeFromTimeByCron(cron, currentTime);
        LocalDateTime nextNextTime = this.getNextTimeFromTimeByCron(cron, nextTime);
        log.debug("Окончание работы метода getDurationByCron() сервиса SchedulerUtilServiceImpl");
        return Duration.between(nextTime, nextNextTime);
    }

    @Override
    public LocalDateTime getPrevTimeFromCurrentByCron(String cron) {
        log.debug("Начало работы метода getPrevTimeFromCurrentByCron() сервиса SchedulerUtilServiceImpl");
        LocalDateTime currentTime = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Duration durationByCron = this.getDurationByCron(cron);
        LocalDateTime nextTime = this.getNextTimeFromTimeByCron(cron, currentTime);
        LocalDateTime prevTime = nextTime.minus(durationByCron);
        log.debug("Окончание работы метода getPrevTimeFromCurrentByCron() сервиса SchedulerUtilServiceImpl");
        return prevTime;
    }

    @Override
    public LocalDateTime getNextTimeFromTimeByCron(String cron, LocalDateTime time) {
        log.debug("Начало работы метода getNextTimeFromTimeByCron() сервиса SchedulerUtilServiceImpl");
        validationCron(cron);
        String textException = "Невозможно определить время следующего срабатывания джобы по крону: " + cron;
        CronExpression expression = CronExpression.parse(cron);
        LocalDateTime nextTime = Optional.ofNullable(expression.next(time))
                .orElseThrow(() -> new RuntimeException(textException));
        log.debug("Окончание работы метода getNextTimeFromTimeByCron() сервиса SchedulerUtilServiceImpl");
        return nextTime;
    }

    private void validationCron(String cron) {
        if (!CronExpression.isValidExpression(cron)) {
            throw new CronException(cron);
        }
    }
}
