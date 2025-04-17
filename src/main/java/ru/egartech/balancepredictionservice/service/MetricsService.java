package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.MetricDto;

import java.util.List;
import java.util.Optional;

public interface MetricsService {
    Optional<List<MetricDto>> getMetrics();
}
