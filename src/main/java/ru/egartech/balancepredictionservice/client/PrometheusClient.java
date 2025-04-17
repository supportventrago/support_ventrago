package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.prometheus.MetricResponseModel;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PrometheusClient {
    Optional<MetricResponseModel> getMetrics(String metricName, LocalDateTime start, LocalDateTime end, String step);
}
