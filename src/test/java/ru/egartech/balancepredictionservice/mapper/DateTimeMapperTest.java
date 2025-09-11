package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class DateTimeMapperTest {

    @InjectMocks
    private SupportMapperImpl supportMapper;

    @Test
    void mapOffsetDateTimeToLocalDateTime_happyPath() {
        OffsetDateTime offsetDateTime = OffsetDateTime.now();

        LocalDateTime localDateTime = supportMapper.mapOffsetDateTimeToLocalDateTime(offsetDateTime);

        assertEquals(localDateTime, offsetDateTime.toLocalDateTime());
    }

    @Test
    void mapBigDecimalToLong_happyPath() {
        BigDecimal bigDecimal = BigDecimal.valueOf(1000000.00);
        Long expected = 100000000L;

        Long actual = supportMapper.mapBigDecimalToLong(bigDecimal);

        assertEquals(expected, actual);
    }

}
