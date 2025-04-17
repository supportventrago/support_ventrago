package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.MetricDto;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.service.*;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalancePredictionServiceImpl implements BalancePredictionService {

    private final MetricsService metricsService;
    private final IntegrationService integrationService;
    private final FileService fileService;
    private final PredictionService predictionService;
    private final MailService mailService;


    @Override
    public void balancePrediction() {
        log.debug("Начало работы метода balancePrediction() сервиса BalancePredictionService");

        log.debug("Получение метрик из Prometheus");
        Optional<List<MetricDto>> metricsFromPrometheus = metricsService.getMetrics();

        log.debug("Если Prometheus недоступен получить метрики из интеграционного сервиса");
        List<MetricDto> metrics = metricsFromPrometheus.orElseGet(() -> integrationService.getMetrics()
                .orElseThrow(() -> new BusinessException("Не удалось получить метрики из всех источников")));

        log.debug("Анализ данных и построение прогнозов");
        fileService.writeToCsvFile(metrics);
        PredictionDto prediction = predictionService.createPrediction();

        log.debug("Отправка уведомлений (почта) о необходимости пополнить баланс");
        switch (prediction.getStatus()) {
            case UP_BALANCE -> {
                log.debug("По результатам расчета необходимо пополнить баланс");
                mailService.sendMail(prediction);
            }
            case NOTHING -> log.debug("По результатам расчета баланс пополнять не требуется");
        }

        log.debug("Окончание работы метода balancePrediction() сервиса BalancePredictionService");
    }
}
