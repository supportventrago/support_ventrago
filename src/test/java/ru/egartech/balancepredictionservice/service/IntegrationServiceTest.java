package ru.egartech.balancepredictionservice.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.egartech.balancepredictionservice.client.IntegrationServiceClient;
import ru.egartech.balancepredictionservice.mapper.IntegrationServiceMapper;
import ru.egartech.balancepredictionservice.model.integrationservice.MetricResponseModel;
import ru.egartech.balancepredictionservice.service.impl.IntegrationServiceImpl;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class})
public class IntegrationServiceTest {

    @Mock
    private IntegrationServiceClient integrationServiceClient;
    @Spy
    private IntegrationServiceMapper integrationServiceMapper;
    @InjectMocks
    private IntegrationServiceImpl integrationService;

    @Test
    @Disabled
    void getMetrics_happyPath() {
        Optional<MetricResponseModel> optional = Optional.of(new MetricResponseModel());

        when(integrationServiceClient.getMetrics()).thenReturn(optional);

        integrationService.getMetrics();

        verify(integrationServiceClient, times(1)).getMetrics();
        verify(integrationServiceMapper, times(1)).mapModelToDto(any());
    }

}
