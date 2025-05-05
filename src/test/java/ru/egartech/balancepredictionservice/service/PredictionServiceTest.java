package ru.egartech.balancepredictionservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;
import ru.egartech.balancepredictionservice.mapper.FileMapper;
import ru.egartech.balancepredictionservice.mapper.PredictionMapper;
import ru.egartech.balancepredictionservice.service.impl.FileServiceImpl;
import ru.egartech.balancepredictionservice.service.impl.PredictionServiceImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith({MockitoExtension.class})
public class PredictionServiceTest {

    @Spy
    private PredictionMapper predictionMapper;
    @InjectMocks
    private PredictionServiceImpl predictionService;

    @Spy
    private FileMapper fileMapper;
    @InjectMocks
    private FileServiceImpl fileService;

    @BeforeEach
    void setUp() {
        String csvFileName = "balance-metrics.csv";
        String csvFilePath = "./src/main/resources/scripts";
        ReflectionTestUtils.setField(fileService, "csvFileName", csvFileName);
        ReflectionTestUtils.setField(fileService, "csvFilePath", csvFilePath);

        LocalDateTime now = LocalDateTime.of(LocalDate.now(), LocalTime.of(LocalTime.now().getHour(), 0, 0));
        BalanceMetricDto metricDto1 = new BalanceMetricDto();
        metricDto1.setTime(now.minusHours(3));
        metricDto1.setValue(1000000L);
        BalanceMetricDto metricDto2 = new BalanceMetricDto();
        metricDto2.setTime(now.minusHours(2));
        metricDto2.setValue(800000L);
        BalanceMetricDto metricDto3 = new BalanceMetricDto();
        metricDto3.setTime(now.minusHours(1));
        metricDto3.setValue(500000L);
        List<BalanceMetricDto> metricDtos = List.of(metricDto1, metricDto2, metricDto3);
        fileService.writeToCsvFile(metricDtos);
    }
    
    @Test
    @Disabled
    void createPrediction_happyPath() {
        String command = "python";
        String scriptName = "prediction-script.py";
        String scriptFolder = "src/main/resources/scripts";
        ReflectionTestUtils.setField(predictionService, "command", command);
        ReflectionTestUtils.setField(predictionService, "scriptName", scriptName);
        ReflectionTestUtils.setField(predictionService, "scriptFolder", scriptFolder);

        List<BalanceMetricDto> metricDtos = List.of(new BalanceMetricDto());
        int countHours = 24;

        BalanceDto balance = predictionService.createPrediction(metricDtos, countHours);

        verify(predictionMapper, times(1)).mapListStringToPredictionDto(any());
        assertEquals(PredictionStatus.UP_BALANCE, balance.getPredictionStatus());
    }

}
