package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class NotificationMapperTest {

    @InjectMocks
    private NotificationMapperImpl notificationMapper;

    @Test
    void mapListStringToPredictionDto_happyPath() {
        long num = 1256;
        long excpectedNum = num / 100;

        BigDecimal actual = notificationMapper.mapLongToBigDecimal(num);

        assertEquals(excpectedNum, actual.longValue());
    }

}
