package ru.egartech.balancepredictionservice.mapper;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class BalanceMapperTest {

    @InjectMocks
    private BalanceMapperImpl balanceMapper;

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void mapListStringToPredictionDto_happyPath() {
        BalanceMetricDto metricDto = new BalanceMetricDto();
        LocalDateTime now = LocalDateTime.of(LocalDate.now(), LocalTime.of(LocalTime.now().getHour(), 0, 0));
        metricDto.setTime(now.minusHours(3));
        metricDto.setValue(1000000L);
        long expectedCurrentBalance = 500000;
        long expectedPredictionBalance = 1054166;
        long expectedDelta = 554166;
        int expectedCountHoursPrediction = 24;
        PredictionStatus expectedStatus = PredictionStatus.UP_BALANCE;
        Integer expectedPrecision = 62;
        List<String> rowData = List.of(
                "Shapiro-Wilk: stat = 0.8073, p = 0.1321",
                "The remains are normal (p > 0.1)",
                "ARCH test: p = nan",
                "Heteroscedasticity DETECTED (p <= 0.1)",
                "Forecast precision: 62.50%",
                "outputCurrentBalance=500000",
                "outputPredictionBalance=1054166",
                "outputDelta=554166",
                "outputCountHoursPrediction=24",
                "outputStatus=UP_BALANCE",
                "outputPrecision=62"
        );

        BalanceDto balanceDto = balanceMapper.mapListStringToPredictionDto(rowData);

        assertEquals(expectedCurrentBalance, balanceDto.getCurrentBalance());
        assertEquals(expectedPredictionBalance, balanceDto.getPredictionBalance());
        assertEquals(expectedDelta, balanceDto.getBalanceReplenishment());
        assertEquals(expectedCountHoursPrediction, balanceDto.getCountHoursPrediction());
        assertEquals(expectedStatus, balanceDto.getPredictionStatus());
        assertEquals(expectedPrecision, balanceDto.getPrecisionPercentage());
    }

}
