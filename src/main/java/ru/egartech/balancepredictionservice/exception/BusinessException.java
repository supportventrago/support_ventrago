package ru.egartech.balancepredictionservice.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
        log.error("Бизнес ошибка: {},", message);
    }
}
