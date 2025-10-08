package ru.egartech.balancepredictionservice.client.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import ru.egartech.balancepredictionservice.client.NotificationServiceClient;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.model.notification.NotificationModel;
import ru.egartech.balancepredictionservice.utils.MessageUtilService;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationServiceClientImpl implements NotificationServiceClient {

    @Value("${application.external-service.notification-service.base-url}")
    private String baseUrl;
    @Value("${application.external-service.notification-service.send-notification}")
    private String path;
    @Value("${webclient.retry.count}")
    private int retriesCount;

    private final WebClient webClient;

    @Override
    public void sendNotification(NotificationModel notificationModel) {
        log.info("Выполняется вызов к внешнему сервису NotificationService {}{}", baseUrl, path);
        log.info("Тело запроса {}", notificationModel);
        webClient.post()
                .uri(baseUrl, uriBuilder -> uriBuilder.path(path).build())
                .bodyValue(notificationModel)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException(
                                MessageUtilService.createExceptionHttpErrorText(
                                        baseUrl,
                                        path,
                                        error.statusCode().toString())
                        )))
                .bodyToMono(Object.class)
                .retryWhen(Retry.backoff(retriesCount, Duration.ofSeconds(3))
                        .jitter(0.2)
                        .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> {
                            throw new WebClientException(MessageUtilService.createExceptionRetryText(
                                    baseUrl,
                                    path,
                                    retrySignal.toString()));
                        }))
                .block();
        log.info("Получен ответ от NotificationService");
    }
}
