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
import ru.egartech.balancepredictionservice.client.BankIntegrationServiceClient;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferRequestModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferResponseModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferStatusResponseModel;
import ru.egartech.balancepredictionservice.utils.MessageUtilService;

import java.time.Duration;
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
    @Value("${webclient.retry.count}")
    private int retriesCount;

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
                        error -> Mono.error(new WebClientException(
                                MessageUtilService.createExceptionHttpErrorText(
                                        baseUrl,
                                        createTransferPath,
                                        error.statusCode().toString())
                        )))
                .bodyToMono(new ParameterizedTypeReference<TransferResponseModel>() {})
                .retryWhen(Retry.backoff(retriesCount, Duration.ofSeconds(3))
                        .jitter(0.2)
                        .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> {
                            throw new WebClientException(MessageUtilService.createExceptionRetryText(
                                    baseUrl,
                                    createTransferPath,
                                    retrySignal.toString()));
                        }))
                .block();
        if (Objects.isNull(response)) {
            throw new WebClientException(MessageUtilService.createExceptionResponseEmptyText(baseUrl, createTransferPath));
        }
        log.info("Получен положительный ответ от BankIntegrationService: {}", response);
        return response;
    }

    @Override
    public TransferStatusResponseModel getTransferByTransactionId(UUID transactionId) {
        log.info("Выполняется вызов к внешнему сервису BankIntegrationService {}{}", baseUrl, getTransferByIdPath);
        log.info("Параметры запроса transactionId={}", transactionId);
        TransferStatusResponseModel response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(getTransferByIdPath)
                        .build(transactionId))
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException(
                                MessageUtilService.createExceptionHttpErrorText(
                                        baseUrl,
                                        getTransferByIdPath,
                                        error.statusCode().toString())
                        )))
                .bodyToMono(new ParameterizedTypeReference<TransferStatusResponseModel>() {})
                .retryWhen(Retry.backoff(retriesCount, Duration.ofSeconds(3))
                        .jitter(0.2)
                        .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> {
                            throw new WebClientException(MessageUtilService.createExceptionRetryText(
                                    baseUrl,
                                    getTransferByIdPath,
                                    retrySignal.toString()));
                        }))
                .block();
        if (Objects.isNull(response)) {
            throw new WebClientException(MessageUtilService.createExceptionResponseEmptyText(baseUrl, getTransferByIdPath));
        }
        log.info("Получен положительный ответ от BankIntegrationService: {}", response);
        return response;
    }
}
