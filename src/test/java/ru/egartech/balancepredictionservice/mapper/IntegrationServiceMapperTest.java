package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.egartech.balancepredictionservice.dto.MetricDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class IntegrationServiceMapperTest {

    @InjectMocks
    private IntegrationServiceMapperImpl integrationServiceMapper;

    @Test
    @Disabled
    void mapModelToDto_happyPath() {
        LocalDateTime time = LocalDateTime.now();
        long value = 1000000;
        Object metricModel = new Object();
        MetricDto expectedMetricDto = new MetricDto();
        expectedMetricDto.setTime(time);
        expectedMetricDto.setValue(value);

        List<MetricDto> actualMetricDtoList = integrationServiceMapper.mapModelToDto(metricModel);
        MetricDto actualMetricDto = actualMetricDtoList.getFirst();

        assertEquals(expectedMetricDto.getTime(), actualMetricDto.getTime());
        assertEquals(expectedMetricDto.getValue(), actualMetricDto.getValue());
    }

}
