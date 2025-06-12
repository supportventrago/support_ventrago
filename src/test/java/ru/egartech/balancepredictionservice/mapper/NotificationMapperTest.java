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
    void mapListStringToPredictionDto_happyPath1() {
        long num = 1249;
        long excpectedNum = num / 100;

        BigDecimal actual = notificationMapper.mapLongToBigDecimal(num);

        assertEquals(excpectedNum, actual.longValue());
    }

    @Test
    void mapListStringToPredictionDto_happyPath2() {
        long num = 1250;
        long excpectedNum = (num / 100) + 1;

        BigDecimal actual = notificationMapper.mapLongToBigDecimal(num);

        assertEquals(excpectedNum, actual.longValue());
    }

}
