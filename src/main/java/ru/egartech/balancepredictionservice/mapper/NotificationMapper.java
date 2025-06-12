package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.model.notification.NotificationModel;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    String MAP_LONG_TO_BIG_DECIMAL = "mapLongToBigDecimal";

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "balanceProvider", source = "balanceProvider")
    @Mapping(target = "currentBalance", source = "currentBalance", qualifiedByName = MAP_LONG_TO_BIG_DECIMAL)
    @Mapping(target = "predictionBalance", source = "predictionBalance", qualifiedByName = MAP_LONG_TO_BIG_DECIMAL)
    @Mapping(target = "delta", source = "balanceReplenishment", qualifiedByName = MAP_LONG_TO_BIG_DECIMAL)
    @Mapping(target = "precision", source = "precisionPercentage")
    NotificationModel mapDtoToModel(BalanceDto dto);

    @Named(MAP_LONG_TO_BIG_DECIMAL)
    default BigDecimal mapLongToBigDecimal(Long longValue) {
        return BigDecimal.valueOf(longValue).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
    }
}
