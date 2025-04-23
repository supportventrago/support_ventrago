package ru.egartech.balancepredictionservice.client.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.egartech.balancepredictionservice.client.CalendarServiceClient;
import ru.egartech.balancepredictionservice.exception.WebClientException;
import ru.egartech.balancepredictionservice.model.calendar.CalendarModel;

@Slf4j
@Component
@RequiredArgsConstructor
public class CalendarServiceClientImpl implements CalendarServiceClient {

    @Value("${application.external-service.calendar-service.base-url}")
    private String baseUrl;
    @Value("${application.external-service.calendar-service.get-calendar}")
    private String path;

    private final WebClient webClient;

    @Override
    public CalendarModel getCalendar(int monthsBeforeToday, int monthsAfterToday, int pageIndex, int sizePage) {
        log.debug("Выполняется вызов к внешнему сервису CalendarService");
        CalendarModel response = webClient.get()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path(path)
                        .queryParam("monthsBeforeToday", monthsBeforeToday)
                        .queryParam("monthsAfterToday", monthsAfterToday)
                        .queryParam("pageIndex", pageIndex)
                        .queryParam("sizePage", sizePage)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        error -> Mono.error(new WebClientException("Внешний сервис - CalendarService, Code - " + error.statusCode())))
                .bodyToMono(new ParameterizedTypeReference<CalendarModel>() {})
                .block();
        log.debug("Получен ответ от CalendarService: {}", response);
        return response;
    }
}
