package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.MetricDto;

import java.util.List;
import java.util.Optional;

public interface IntegrationService {
    Optional<List<MetricDto>> getMetrics();
}
