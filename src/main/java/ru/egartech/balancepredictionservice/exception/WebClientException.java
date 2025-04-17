package ru.egartech.balancepredictionservice.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WebClientException extends RuntimeException {
    public WebClientException(String message) {
        super(message);
        log.error("Ошибка при интеграции: {},", message);
    }
}
