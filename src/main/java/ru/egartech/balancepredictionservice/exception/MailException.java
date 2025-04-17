package ru.egartech.balancepredictionservice.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MailException extends RuntimeException {
    public MailException(String message) {
        super(message);
        log.error("Ошибка при отправке письма: {},", message);
    }
}
