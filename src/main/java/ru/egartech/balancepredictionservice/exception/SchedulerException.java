package ru.egartech.balancepredictionservice.exception;

import ru.egartech.balancepredictionservice.dto.enumeration.SchedulerType;

public class SchedulerException extends RuntimeException {
    public SchedulerException(SchedulerType schedulerType, Exception e) {
        super("Ошибка в процессе работы шедулера " + schedulerType.name(), e);
    }
}
