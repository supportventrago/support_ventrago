package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class NotificationMapperTest {

    @InjectMocks
    private NotificationMapperImpl notificationMapper;

    @ParameterizedTest
    @CsvSource({"1249,12.49", "0,0.00", "10,0.10"})
    void mapListStringToPredictionDto_happyPath1(long num, String expected) {
        BigDecimal expectedNumb = new BigDecimal(expected);

        BigDecimal actual = notificationMapper.mapLongToBigDecimal(num);

        assertEquals(expectedNumb, actual);
    }

}
