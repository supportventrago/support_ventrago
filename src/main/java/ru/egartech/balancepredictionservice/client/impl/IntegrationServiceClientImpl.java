package ru.egartech.balancepredictionservice.client.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.egartech.balancepredictionservice.client.IntegrationServiceClient;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.model.integrationservice.MetricResponseModel;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class IntegrationServiceClientImpl implements IntegrationServiceClient {

    @Value("${application.external-service.integration-service.base-url}")
    private String baseUrl;
    @Value("${application.external-service.integration-service.get-metrics-path}")
    private String getMetricsPath;

    private final WebClient webClient;

    @Override
    public Optional<MetricResponseModel> getMetrics() {
        log.debug("Выполняется вызов к внешнему сервису IntegrationService, эндпойнт ");
        Optional<MetricResponseModel> response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(getMetricsPath)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - IntegrationService, Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<MetricResponseModel>() {
                })
                .blockOptional();
        log.debug("Получен ответ от IntegrationService: {}", response);
        return response;
    }
}
