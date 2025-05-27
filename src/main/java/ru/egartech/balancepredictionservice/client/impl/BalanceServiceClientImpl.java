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
import ru.egartech.balancepredictionservice.model.balance.BalanceDataResponseModel;

import java.time.LocalDate;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class BalanceServiceClientImpl implements BalanceServiceClient {

    @Value("${application.external-service.balance-service.base-url}")
    private String baseUrl;
    @Value("${application.external-service.balance-service.get-balance-range}")
    private String path;

    private final WebClient webClient;

    @Override
    public BalanceDataResponseModel getBalanceRange(BalanceProvider balanceProvider,
                                                    LocalDate start,
                                                    LocalDate end,
                                                    int step,
                                                    int pageIndex,
                                                    int sizePage) {
        log.info("Выполняется вызов к внешнему сервису BalanceService {}{}", baseUrl, path);
        log.info("Параметры запроса balanceProvider={} start={} end={} step={} pageIndex={} sizePage={} ", balanceProvider, start, end, step, pageIndex, sizePage);
        BalanceDataResponseModel response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(path)
                        .queryParam("balanceProvider", balanceProvider)
                        .queryParam("start", start)
                        .queryParam("end", end)
                        .queryParam("step", step)
                        .queryParam("pageIndex", pageIndex)
                        .queryParam("sizePage", sizePage)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - BalanceService, Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<BalanceDataResponseModel>() {})
                .block();
        if (Objects.isNull(response) || response.getBalanceList().isEmpty()) {
            throw new WebClientException("Внешний сервис BalanceService вернул пустой ответ");
        }
        log.info("Получен ответ от BalanceService: {}...", response.toString10Elements());
        return response;
    }
}
