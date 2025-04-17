package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.egartech.balancepredictionservice.dto.MetricDto;
import ru.egartech.balancepredictionservice.model.prometheus.DataModel;
import ru.egartech.balancepredictionservice.model.prometheus.MetricResponseModel;
import ru.egartech.balancepredictionservice.model.prometheus.ResultModel;
import ru.egartech.balancepredictionservice.model.prometheus.ResultTypeModelEnum;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class PrometheusMapperTest {

    private final MetricResponseModel metricResponseModel = new MetricResponseModel();
    private final MetricDto expectedMetricDto = new MetricDto();

    @InjectMocks
    private PrometheusMapperImpl prometheusMapper;

    @BeforeEach
    void setUp() {
        DataModel dataModel = new DataModel();
        dataModel.setResultType(ResultTypeModelEnum.vector);
        ResultModel resultModel = new ResultModel();
        resultModel.setValues(List.of(List.of(1743508800, "1000000")));
        dataModel.setResult(List.of(resultModel));
        metricResponseModel.setData(dataModel);

        expectedMetricDto.setTime(LocalDateTime.ofInstant(Instant.ofEpochSecond(1743508800), TimeZone.getDefault().toZoneId()));
        expectedMetricDto.setValue(100000000L);
    }


    @Test
    void mapModelToOptionalDto_happyPath() {
        Optional<List<MetricDto>> actualOptionalMetrics = prometheusMapper.mapModelToOptionalDto(metricResponseModel);
        MetricDto actualMetricDto = actualOptionalMetrics.orElseThrow().getFirst();

        assertEquals(actualMetricDto.getValue(), expectedMetricDto.getValue());
        assertEquals(actualMetricDto.getTime(), expectedMetricDto.getTime());
    }

    @Test
    void mapModelToDto_happyPath() {
        List<MetricDto> actualMetrics = prometheusMapper.mapModelToDto(metricResponseModel);
        MetricDto actualMetricDto = actualMetrics.getFirst();

        assertEquals(actualMetricDto.getValue(), expectedMetricDto.getValue());
        assertEquals(actualMetricDto.getTime(), expectedMetricDto.getTime());
    }

}
