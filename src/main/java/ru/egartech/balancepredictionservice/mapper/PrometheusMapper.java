package ru.egartech.balancepredictionservice.mapper;

import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Mapper;
import ru.egartech.balancepredictionservice.dto.MetricDto;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.model.prometheus.MetricResponseModel;
import ru.egartech.balancepredictionservice.model.prometheus.ResultModel;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;

@Slf4j
@Mapper(componentModel = "spring")
public abstract class PrometheusMapper {

    public List<MetricDto> mapModelToDto(MetricResponseModel metricModel) {
        ResultModel resultModel = metricModel.getData().getResult().stream()
                .findFirst()
                .orElseThrow(() -> new BusinessException("Не найдены метрики в ответе от Prometheus"));
        return resultModel.getValues().stream()
                .map(this::mapListObjectToMetricDto)
                .toList();
    }

    public Optional<List<MetricDto>> mapModelToOptionalDto(MetricResponseModel metricModel) {
        Optional<ResultModel> result = metricModel.getData().getResult().stream().findFirst();
        if (result.isEmpty()) {
            log.debug("Не найдены метрики в ответе от Prometheus");
            return Optional.empty();
        }
        return Optional.of(result.get().getValues().stream().map(this::mapListObjectToMetricDto).toList());
    }

    private MetricDto mapListObjectToMetricDto(List<Object> values) {
        MetricDto metricDto = new MetricDto();
        if (values.getFirst() instanceof Integer) {
            metricDto.setTime(LocalDateTime.ofInstant(Instant.ofEpochSecond((Integer) values.getFirst()), TimeZone.getDefault().toZoneId()));
        }
        if (values.getLast() instanceof String) {
            metricDto.setValue(convertToCents(Long.parseLong((String) values.getLast())));
        }
        return metricDto;
    }

    private long convertToCents(long rub) {
        return rub * 100;
    }
}
