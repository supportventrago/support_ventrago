package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.client.IntegrationServiceClient;
import ru.egartech.balancepredictionservice.dto.MetricDto;
import ru.egartech.balancepredictionservice.mapper.IntegrationServiceMapper;
import ru.egartech.balancepredictionservice.model.integrationservice.MetricResponseModel;
import ru.egartech.balancepredictionservice.service.IntegrationService;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class IntegrationServiceImpl implements IntegrationService {

    private final IntegrationServiceClient integrationServiceClient;
    private final IntegrationServiceMapper integrationServiceMapper;

    @Override
    public Optional<List<MetricDto>> getMetrics() {
        log.debug("Начало работы метода getMetrics() сервиса MetricsServiceImpl");
        Optional<MetricResponseModel> metrics = integrationServiceClient.getMetrics();
        Optional<List<MetricDto>> metricDtos = metrics.map(integrationServiceMapper::mapModelToDto);
        log.debug("Окончание работы метода getMetrics() сервиса MetricsServiceImpl");
        return metricDtos;
    }
}
