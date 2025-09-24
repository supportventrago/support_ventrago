package ru.egartech.balancepredictionservice.client.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.egartech.balancepredictionservice.client.BalanceServiceClient;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.model.balance.CurrentBalanceModel;
import ru.egartech.balancepredictionservice.model.balance.WriteOffDataResponseModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class BalanceServiceClientImpl implements BalanceServiceClient {

    @Value("${application.external-service.balance-service.base-url}")
    private String baseUrl;
    @Value("${application.external-service.balance-service.get-write-off-transactional}")
    private String writeOffTransactionalPath;
    @Value("${application.external-service.balance-service.get-current-balance}")
    private String currentBalancePath;

    private final WebClient webClient;

    @Override
    public WriteOffDataResponseModel getWriteOffTransaction(BalanceProvider balanceProvider, LocalDateTime start, LocalDateTime end, int pageIndex, int sizePage) {
        log.info("Выполняется вызов к внешнему сервису BalanceService {}{}", baseUrl, writeOffTransactionalPath);
        log.info("Параметры запроса balanceProvider={} start={} end={} pageIndex={} sizePage={} ",
                balanceProvider,
                start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                pageIndex,
                sizePage);
        WriteOffDataResponseModel response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(writeOffTransactionalPath)
                        .queryParam("balanceProvider", balanceProvider)
                        .queryParam("start", start)
                        .queryParam("end", end)
                        .queryParam("pageIndex", pageIndex)
                        .queryParam("sizePage", sizePage)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - BalanceService, Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<WriteOffDataResponseModel>() {})
                .block();
        if (Objects.isNull(response) || response.getMetricList().isEmpty()) {
            throw new WebClientException("Внешний сервис BalanceService вернул пустой ответ");
        }
        log.info("Получен ответ от BalanceService: {}...", response.toString10Elements());
        return response;
    }

    @Override
    public CurrentBalanceModel getCurrentBalance(BalanceProvider balanceProvider) {
        log.info("Выполняется вызов к внешнему сервису BalanceService {}{}", baseUrl, currentBalancePath);
        log.info("Параметры запроса balanceProvider={}", balanceProvider);
        CurrentBalanceModel response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(currentBalancePath)
                        .queryParam("balanceProvider", balanceProvider)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - BalanceService, Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<CurrentBalanceModel>() {})
                .block();
        if (Objects.isNull(response)) {
            throw new WebClientException("Внешний сервис BalanceService вернул пустой ответ");
        }
        log.info("Получен ответ от BalanceService: {}...", response);
        return response;
    }
}
