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
import ru.egartech.balancepredictionservice.model.bankintegration.TransferRequestModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferResponseModel;

import java.util.Objects;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BankIntegrationServiceClientImpl implements BankIntegrationServiceClient {

    @Value("${application.external-service.bank-integration-service.base-url}")
    private String baseUrl;
    @Value("${application.external-service.bank-integration-service.create-transfer-path}")
    private String createTransferPath;
    @Value("${application.external-service.bank-integration-service.get-transfer-by-id-path}")
    private String getTransferByIdPath;

    private final WebClient webClient;

    @Override
    public TransferResponseModel createTransfer(TransferRequestModel request) {
        log.info("Выполняется вызов к внешнему сервису BankIntegrationService {}{}", baseUrl, createTransferPath);
        log.info("Тело запроса: {}", request);
        TransferResponseModel response = webClient.post()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(createTransferPath)
                        .build())
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - BalanceService, Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<TransferResponseModel>() {})
                .block();
        if (Objects.isNull(response)) {
            throw new WebClientException("Внешний сервис - " + baseUrl + " вернул пустой ответ");
        }
        log.info("Получен положительный ответ от BankIntegrationService: {}", response);
        return response;
    }

    @Override
    public TransferResponseModel getTransferById(UUID externalTransferId) {
        log.info("Выполняется вызов к внешнему сервису BankIntegrationService {}{}", baseUrl, getTransferByIdPath);
        log.info("Параметры запроса externalTransferId={}", externalTransferId);
        TransferResponseModel response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(getTransferByIdPath)
                        .build(externalTransferId))
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - " + baseUrl + ", Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<TransferResponseModel>() {})
                .block();
        if (Objects.isNull(response)) {
            throw new WebClientException("Внешний сервис - " + baseUrl + " вернул пустой ответ");
        }
        log.info("Получен положительный ответ от BankIntegrationService: {}", response);
        return response;
    }
}
