package ru.egartech.balancepredictionservice.client.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.egartech.balancepredictionservice.client.BankIntegrationServiceClient;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.model.balance.BalanceDataResponseModel;
import ru.egartech.balancepredictionservice.model.bankintegration.AccountReplenishmentModel;

@Slf4j
@Component
@RequiredArgsConstructor
public class BankIntegrationServiceClientImpl implements BankIntegrationServiceClient {

    @Value("${application.external-service.bank-integration-service.base-url}")
    private String baseUrl;
    @Value("${application.external-service.bank-integration-service.send-account-replenishment-path}")
    private String sendAccountReplenishmentPath;

    private final WebClient webClient;

    @Override
    public void sendAccountReplenishment(AccountReplenishmentModel model) {
        log.info("Выполняется вызов к внешнему сервису BankIntegrationService {}{}", baseUrl, sendAccountReplenishmentPath);
//        log.info("Параметры запроса balanceProvider={} start={} end={} step={} pageIndex={} sizePage={} ", balanceProvider, start, end, step, pageIndex, sizePage);
        webClient.post()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(sendAccountReplenishmentPath)
//                        .queryParam("balanceProvider", balanceProvider)
//                        .queryParam("start", start)
//                        .queryParam("end", end)
//                        .queryParam("step", step)
//                        .queryParam("pageIndex", pageIndex)
//                        .queryParam("sizePage", sizePage)
                        .build())
                .bodyValue(model)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - BalanceService, Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<BalanceDataResponseModel>() {})
                .block();
        log.info("Получен положительный ответ от BankIntegrationService");
    }
}
