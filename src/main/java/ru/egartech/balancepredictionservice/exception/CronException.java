package ru.egartech.balancepredictionservice.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CronException extends RuntimeException {
    public CronException(String cron) {
        super("Ошибка в процессе обработки cron выражения " + cron);
        log.error("Ошибка в процессе обработки cron выражения {}", cron);
    }
}
