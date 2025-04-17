package ru.egartech.balancepredictionservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.egartech.balancepredictionservice.client.PrometheusClient;
import ru.egartech.balancepredictionservice.dto.MetricDto;
import ru.egartech.balancepredictionservice.mapper.PrometheusMapper;
import ru.egartech.balancepredictionservice.model.prometheus.MetricResponseModel;
import ru.egartech.balancepredictionservice.service.impl.MetricsServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class})
public class MetricsServiceTest {

    @Mock
    private PrometheusClient prometheusClient;
    @Mock
    private PrometheusMapper prometheusMapper;

    @InjectMocks
    private MetricsServiceImpl metricsService;

    @Test
    void getMetrics_happyPath() {

        int countMonths = 3;
        String metricName = "balance";
        String step = "1h";
        ReflectionTestUtils.setField(metricsService, "countMonths", countMonths);
        ReflectionTestUtils.setField(metricsService, "metricName", metricName);
        ReflectionTestUtils.setField(metricsService, "step", step);

        Optional<MetricResponseModel> optionalMetricResponseModel = Optional.of(new MetricResponseModel());
        Optional<List<MetricDto>> optionalMetricDtoList = Optional.of(List.of(new MetricDto()));

        when(prometheusClient.getMetrics(any(), any(), any(), any())).thenReturn(optionalMetricResponseModel);
        when(prometheusMapper.mapModelToOptionalDto(any())).thenReturn(optionalMetricDtoList);

        metricsService.getMetrics();

        verify(prometheusClient, times(1)).getMetrics(any(), any(), any(), any());
        verify(prometheusMapper, times(1)).mapModelToOptionalDto(any());
    }

}
