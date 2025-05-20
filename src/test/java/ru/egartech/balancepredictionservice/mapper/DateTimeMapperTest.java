package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class DateTimeMapperTest {

    @InjectMocks
    private DateTimeMapperImpl dateTimeMapper;

    @Test
    void mapOffsetDateTimeToLocalDateTime_happyPath() {
        OffsetDateTime offsetDateTime = OffsetDateTime.now();

        LocalDateTime localDateTime = dateTimeMapper.mapOffsetDateTimeToLocalDateTime(offsetDateTime);

        assertEquals(localDateTime, offsetDateTime.toLocalDateTime());
    }

}
