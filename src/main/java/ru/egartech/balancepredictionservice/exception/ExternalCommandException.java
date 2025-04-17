package ru.egartech.balancepredictionservice.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ExternalCommandException extends RuntimeException {
    public ExternalCommandException(String command) {
        super(command);
        log.error("Ошибка при вызове внешней команды: {}", command);
    }
}
