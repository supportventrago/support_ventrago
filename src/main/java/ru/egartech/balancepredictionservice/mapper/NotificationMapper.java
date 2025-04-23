package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.model.notification.NotificationModel;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "currentBalance", source = "currentBalance")
    @Mapping(target = "predictionBalance", source = "predictionBalance")
    @Mapping(target = "delta", source = "delta")
    @Mapping(target = "precision", source = "precision")
    NotificationModel mapDtoToModel(PredictionDto dto);
}
