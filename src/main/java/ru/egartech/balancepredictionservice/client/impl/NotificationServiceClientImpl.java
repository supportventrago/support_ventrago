package ru.egartech.balancepredictionservice.client.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.egartech.balancepredictionservice.client.NotificationServiceClient;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.model.notification.NotificationModel;

import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationServiceClientImpl implements NotificationServiceClient {

    @Value("${application.external-service.notification-service.base-url}")
    private String baseUrl;
    @Value("${application.external-service.notification-service.send-notification}")
    private String path;

    private final WebClient webClient;

    @Override
    public void sendNotification(NotificationModel notificationModel) {
        log.debug("Выполняется вызов к внешнему сервису NotificationService");
        webClient.post()
                .uri(baseUrl, uriBuilder -> uriBuilder.path(path).build())
                .bodyValue(notificationModel)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - NotificationService, Code - " + error.statusCode())))
                .bodyToMono(Object.class)
                .block();
        log.debug("Получен ответ от NotificationService");
    }
}
