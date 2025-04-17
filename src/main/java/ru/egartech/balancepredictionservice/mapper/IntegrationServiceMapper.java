package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.Mapper;
import ru.egartech.balancepredictionservice.dto.MetricDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IntegrationServiceMapper {

    default List<MetricDto> mapModelToDto(Object metricModel) {
        MetricDto metricDto = new MetricDto();
        return List.of(metricDto);
    }
}
