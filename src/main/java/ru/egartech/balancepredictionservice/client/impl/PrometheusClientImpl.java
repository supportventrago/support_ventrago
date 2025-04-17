package ru.egartech.balancepredictionservice.client.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.egartech.balancepredictionservice.client.PrometheusClient;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.model.prometheus.MetricResponseModel;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Slf4j
@Component("prometheusClient")
@RequiredArgsConstructor
public class PrometheusClientImpl implements PrometheusClient {

    @Value("${application.external-service.prometheus.base-url}")
    private String baseUrl;
    @Value("${application.external-service.prometheus.get-metrics-path}")
    private String getMetricsPath;

    private final WebClient webClient;

    @Override
    public Optional<MetricResponseModel> getMetrics(String metricName, LocalDateTime start, LocalDateTime end, String step) {
        log.debug("Выполняется вызов к внешнему сервису Prometheus");
        Optional<MetricResponseModel> response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(getMetricsPath)
                        // query=<string>: Строка запроса выражения Prometheus.
                        .queryParam("query", metricName)
                        // start=<rfc3339 | unix_timestamp>: Начальная временная метка, включительно.
                        .queryParam("start", start.atZone(ZoneId.systemDefault()).toEpochSecond())
                        // end=<rfc3339 | unix_timestamp>: Конечная временная метка, включительно.
                        .queryParam("end", end.atZone(ZoneId.systemDefault()).toEpochSecond())
                        // step=<duration | float>: Ширина шага разрешения запроса в duration формате числа с плавающей точкой или в секундах.
                        .queryParam("step", step)
                        // timeout=<duration>: Тайм-аут оценки. Необязательно. По умолчанию и ограничено значением флага -query.timeout.
                        //.queryParam("timeout", "1000")
                        // limit=<number>: Максимальное количество возвращаемых серий. Необязательно. 0 означает отключено.
                        //.queryParam("limit", "0")
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - Prometheus, Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<MetricResponseModel>() {})
                .blockOptional();
        log.debug("Получен ответ от Prometheus: {}", response);
        return response;
    }

}
