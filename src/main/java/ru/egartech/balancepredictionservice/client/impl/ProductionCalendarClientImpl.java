package ru.egartech.balancepredictionservice.client.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import ru.egartech.balancepredictionservice.client.ProductionCalendarClient;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.utils.MessageUtilService;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionCalendarClientImpl implements ProductionCalendarClient {

    private static final String DELIMITER = ",";

    @Value("${application.external-service.production-calendar.base-url}")
    private String baseUrl;
    @Value("${application.external-service.production-calendar.get-data}")
    private String path;
    @Value("${webclient.retry.count}")
    private int retriesCount;

    private final WebClient webClient;

    @Override
    public List<Integer> getCalendarFromYear(int year) {
        log.info("Выполняется вызов к внешнему сервису ProductionCalendar {}{}", baseUrl, path);
        log.info("Параметры запроса year={} delimeter={}", year, DELIMITER);
        String response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(path)
                        .queryParam("year", year)
                        .queryParam("delimeter", DELIMITER)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException(
                                MessageUtilService.createExceptionHttpErrorText(
                                        baseUrl,
                                        path,
                                        error.statusCode().toString())
                        )))
                .bodyToMono(new ParameterizedTypeReference<String>() {})
                .retryWhen(Retry.backoff(retriesCount, Duration.ofSeconds(3))
                        .jitter(0.2)
                        .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> {
                            throw new WebClientException(MessageUtilService.createExceptionRetryText(
                                    baseUrl,
                                    path,
                                    retrySignal.toString()));
                        }))
                .block();

        if (Objects.isNull(response) || response.isBlank()) {
            throw new WebClientException(MessageUtilService.createExceptionResponseEmptyText(baseUrl, path));
        }
        log.info("Получен ответ от ProductionCalendar: {}", response);
        return Arrays.stream(response.split(DELIMITER))
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }
}
