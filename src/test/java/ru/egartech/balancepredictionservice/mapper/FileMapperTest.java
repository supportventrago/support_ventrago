package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith({MockitoExtension.class})
public class FileMapperTest {

    @InjectMocks
    private FileMapperImpl fileMapper;

    @Test
    void mapDtoToModel_happyPath() {
        BalanceMetricDto metricDto = new BalanceMetricDto();
        LocalDateTime now = LocalDateTime.of(LocalDate.now(), LocalTime.of(LocalTime.now().getHour(), 0, 0));
        metricDto.setTime(now.minusHours(3));
        metricDto.setValue(1000000L);
        String expectedString = metricDto.getTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "," + metricDto.getValue();

        String actualString = fileMapper.mapMetricDtoToStringCsv(metricDto);

        assertTrue(expectedString.contains(actualString));
    }

}
