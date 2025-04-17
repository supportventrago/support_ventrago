package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.integrationservice.MetricResponseModel;

import java.util.Optional;

public interface IntegrationServiceClient {
    Optional<MetricResponseModel> getMetrics();
}
