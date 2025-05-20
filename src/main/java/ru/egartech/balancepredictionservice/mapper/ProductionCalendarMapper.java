package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.entity.ProductionCalendarEntity;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductionCalendarMapper {

    List<ProductionCalendarDto> mapListEntityToListDto(List<ProductionCalendarEntity> productionCalendarEntities);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "date", source = "date")
    @Mapping(target = "type", source = "type")
    @Mapping(target = "riskCoefficient", source = "riskCoefficient")
    ProductionCalendarDto mapEntityToDto(ProductionCalendarEntity dto);
}
