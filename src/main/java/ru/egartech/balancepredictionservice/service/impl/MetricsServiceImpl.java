package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.client.PrometheusClient;
import ru.egartech.balancepredictionservice.dto.MetricDto;
import ru.egartech.balancepredictionservice.mapper.PrometheusMapper;
import ru.egartech.balancepredictionservice.model.prometheus.MetricResponseModel;
import ru.egartech.balancepredictionservice.service.MetricsService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsServiceImpl implements MetricsService {

    @Value("${application.external-service.prometheus.count-months-for-selection}")
    private int countMonths;
    @Value("${application.external-service.prometheus.metric-name}")
    private String metricName;
    @Value("${application.external-service.prometheus.step-for-selection}")
    private String step;

    private final PrometheusClient prometheusClient;
    private final PrometheusMapper prometheusMapper;

    @Override
    public Optional<List<MetricDto>> getMetrics() {
        log.debug("Начало работы метода getMetrics() сервиса MetricsServiceImpl");
        LocalTime localTimeNow = LocalTime.of(LocalTime.now().getHour(), 0, 0);
        LocalDateTime end = LocalDateTime.of(LocalDate.now(), localTimeNow);
        LocalDateTime start = end.minusMonths(countMonths);
        Optional<MetricResponseModel> prometheusMetrics = prometheusClient.getMetrics(metricName, start, end, step);
        Optional<List<MetricDto>> metricDtos = prometheusMetrics.flatMap(prometheusMapper::mapModelToOptionalDto);
        log.debug("Окончание работы метода getMetrics() сервиса MetricsServiceImpl");
        return metricDtos;
    }
}
