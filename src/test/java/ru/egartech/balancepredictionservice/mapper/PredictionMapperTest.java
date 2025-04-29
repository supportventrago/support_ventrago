package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class PredictionMapperTest {

    @InjectMocks
    private PredictionMapperImpl predictionMapper;

    @Test
    void mapDtoToModel_happyPath() {
        BalanceMetricDto metricDto = new BalanceMetricDto();
        LocalDateTime now = LocalDateTime.of(LocalDate.now(), LocalTime.of(LocalTime.now().getHour(), 0, 0));
        metricDto.setTime(now.minusHours(3));
        metricDto.setValue(1000000L);
        BigDecimal expectedCurrentBalance = BigDecimal.valueOf(500000).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal expectedPredictionBalance = BigDecimal.valueOf(1054166).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal expectedDelta = BigDecimal.valueOf(554166).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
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
                "outputStatus=UP_BALANCE",
                "outputPrecision=62"
        );

        PredictionDto predictionDto = predictionMapper.mapListStringToPredictionDto(rowData);

        assertEquals(expectedCurrentBalance, predictionDto.getCurrentBalance());
        assertEquals(expectedPredictionBalance, predictionDto.getPredictionBalance());
        assertEquals(expectedDelta, predictionDto.getDelta());
        assertEquals(expectedStatus, predictionDto.getStatus());
        assertEquals(expectedPrecision, predictionDto.getPrecision());
    }

}
