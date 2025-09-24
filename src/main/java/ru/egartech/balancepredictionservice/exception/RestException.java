package ru.egartech.balancepredictionservice.exception;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
@Getter
public class RestException extends RuntimeException {

    private final String message;
    private final HttpStatus status;

    public RestException(String message, HttpStatus status) {
        super(message);
        this.message = message;
        this.status = status;
        log.error("Ошибка в процессе отработки REST запроса: {},", message);
    }
}
