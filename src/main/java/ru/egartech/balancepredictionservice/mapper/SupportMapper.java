package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.Mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Mapper(componentModel = "spring")
public interface SupportMapper {

    default LocalDateTime mapOffsetDateTimeToLocalDateTime(OffsetDateTime offsetDateTime) {
        return offsetDateTime.toLocalDateTime();
    }

    default Long mapBigDecimalToLong(BigDecimal bigDecimal) {
        return bigDecimal.multiply(BigDecimal.valueOf(100)).longValue();
    }

    default BigDecimal mapLongToBigDecimal(Long longValue) {
        return BigDecimal.valueOf(longValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
