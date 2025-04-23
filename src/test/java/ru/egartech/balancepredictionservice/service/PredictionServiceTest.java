package ru.egartech.balancepredictionservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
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
        BalanceDto metricDto1 = new BalanceDto();
        metricDto1.setTime(now.minusHours(3));
        metricDto1.setValue(1000000L);
        BalanceDto metricDto2 = new BalanceDto();
        metricDto2.setTime(now.minusHours(2));
        metricDto2.setValue(800000L);
        BalanceDto metricDto3 = new BalanceDto();
        metricDto3.setTime(now.minusHours(1));
        metricDto3.setValue(500000L);
        List<BalanceDto> metricDtos = List.of(metricDto1, metricDto2, metricDto3);
        fileService.writeToCsvFile(metricDtos);
    }
    
    @Test
    void createPrediction_happyPath() {
        String command = "python";
        String scriptName = "prediction-script.py";
        String scriptFolder = "src/main/resources/scripts";
        ReflectionTestUtils.setField(predictionService, "command", command);
        ReflectionTestUtils.setField(predictionService, "scriptName", scriptName);
        ReflectionTestUtils.setField(predictionService, "scriptFolder", scriptFolder);

        PredictionDto prediction = predictionService.createPrediction();

        verify(predictionMapper, times(1)).mapListStringToPredictionDto(any());
        assertEquals(PredictionDto.PredictionStatus.UP_BALANCE, prediction.getStatus());
    }

}
