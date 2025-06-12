package ru.egartech.balancepredictionservice.mapper;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith({MockitoExtension.class})
public class FileMapperTest {

    @InjectMocks
    private FileMapperImpl fileMapper;

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void mapBalanceDtoToStringCsv_happyPath() {
        BalanceMetricDto metricDto = new BalanceMetricDto();
        LocalDateTime now = LocalDateTime.of(LocalDate.now(), LocalTime.of(LocalTime.now().getHour(), 0, 0));
        metricDto.setTime(now.minusHours(3));
        metricDto.setValue(1000000L);
        metricDto.setRiskCoefficient(BigDecimal.valueOf(1.3));
        String expectedString = String.join(",",
                metricDto.getTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                metricDto.getValue().toString(),
                metricDto.getRiskCoefficient().toString());

        String actualString = fileMapper.mapBalanceDtoToStringCsv(metricDto);

        assertTrue(expectedString.contains(actualString));
    }

    @Test
    @Disabled
    void mapCalendarDtoListToStringCsvList_happyPath() {
        ProductionCalendarDto productionCalendarDto1 = new ProductionCalendarDto();
        productionCalendarDto1.setDate(LocalDate.now());
        productionCalendarDto1.setRiskCoefficient(BigDecimal.valueOf(1.15));
        ProductionCalendarDto productionCalendarDto2 = new ProductionCalendarDto();
        productionCalendarDto2.setDate(LocalDate.now().plusDays(1));
        productionCalendarDto2.setRiskCoefficient(BigDecimal.valueOf(1.3));
        List<ProductionCalendarDto> productionCalendarDtoList = List.of(productionCalendarDto1, productionCalendarDto2);
        LocalDateTime start = LocalDateTime.of(LocalDate.now(), LocalTime.of(LocalTime.now().getHour(), 0, 0));
        int step = 3600;
        int hours = 24;
//        String expectedString = String.join(",",
//                metricDto.getTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
//                metricDto.getValue().toString(),
//                metricDto.getRiskCoefficient().toString());
        List<String> actualListString = fileMapper.mapCalendarDtoListToStringCsvList(productionCalendarDtoList, start, step, hours);

        assertEquals(24, actualListString.size());
    }

}
