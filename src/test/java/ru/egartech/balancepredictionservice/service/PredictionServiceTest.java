package ru.egartech.balancepredictionservice.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.internal.creation.MockSettingsImpl;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.exception.ExternalCommandException;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.service.impl.PredictionServiceImpl;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Answers.RETURNS_MOCKS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
public class PredictionServiceTest {

    @Mock
    private FileService fileService;
    @Mock
    private BalanceMapper balanceMapper;
    @InjectMocks
    private PredictionServiceImpl predictionService;

    private List<BalanceMetricDto> metricDtos;
    private List<ProductionCalendarDto> productionCalendarDtos;
    private final String command = "python";
    private final String scriptName = "prediction-script.py";
    private final String scriptFolder = "src/main/resources/scripts";

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);

        ReflectionTestUtils.setField(predictionService, "command", command);
        ReflectionTestUtils.setField(predictionService, "scriptName", scriptName);
        ReflectionTestUtils.setField(predictionService, "scriptFolder", scriptFolder);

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
        metricDtos = List.of(metricDto1, metricDto2, metricDto3);
    }
    
    @Test
    void createPrediction_happyPath(CapturedOutput output) {
        String balanceDataFilename = "balance-metrics.csv";
        String calendarDataFilename = "calendar.csv";

        MockedConstruction<ProcessBuilder> mocked = mockConstruction(
                ProcessBuilder.class,
                context -> new MockSettingsImpl<>().defaultAnswer( RETURNS_MOCKS ),
                (builderMock, context) -> {
                    Process processMock = mock(Process.class);
                    when(builderMock.start()).thenReturn(processMock);
                    when(processMock.getInputStream()).thenReturn(InputStream.nullInputStream());
                });

        when(fileService.writeToCsvFileBalanceList(any())).thenReturn(balanceDataFilename);
        when(fileService.writeToCsvFilePredictionCalendarList(any(), any())).thenReturn(calendarDataFilename);
        when(balanceMapper.mapListStringToPredictionDto(any())).thenReturn(new BalanceDto());

        predictionService.createPrediction(metricDtos, productionCalendarDtos, any());

        verify(fileService, times(1)).writeToCsvFileBalanceList(any());
        verify(fileService, times(1)).writeToCsvFilePredictionCalendarList(any(), any());
        verify(balanceMapper, times(1)).mapListStringToPredictionDto(any());
        List<String> logs = List.of(
                "Начало работы метода createPrediction() сервиса PredictionServiceImpl",
                String.join(" ", "Вызов python скрипта следующей командой:", command, scriptName, balanceDataFilename, calendarDataFilename),
                "Логи python скрипта:\n",
                "Обработанные данные от python скрипта:",
                "Окончание работы метода createPrediction() сервиса PredictionServiceImpl"
        );
        assertThat(output).contains(logs);
        mocked.close();
    }

    @Test
    void createPrediction_whenIOException(CapturedOutput output) {
        String balanceDataFilename = "balance-metrics.csv";
        String calendarDataFilename = "forecast-metrics.csv";

        MockedConstruction<ProcessBuilder> mocked = mockConstruction(
                ProcessBuilder.class,
                context -> new MockSettingsImpl<>().defaultAnswer( RETURNS_MOCKS ),
                (builderMock, context) -> {
                    Process processMock = mock(Process.class);
                    doThrow(IOException.class).when(builderMock).start();
                });

        when(fileService.writeToCsvFileBalanceList(any())).thenReturn(balanceDataFilename);
        when(fileService.writeToCsvFilePredictionCalendarList(any(), any())).thenReturn(calendarDataFilename);

        ExternalCommandException exception = assertThrows(
                ExternalCommandException.class,
                () -> predictionService.createPrediction(metricDtos, productionCalendarDtos, any())
        );

        verify(fileService, times(1)).writeToCsvFileBalanceList(any());
        verify(fileService, times(1)).writeToCsvFilePredictionCalendarList(any(), any());
        List<String> logs = List.of(
                "Начало работы метода createPrediction() сервиса PredictionServiceImpl",
                String.join(" ", "Вызов python скрипта следующей командой:", command, scriptName, balanceDataFilename, calendarDataFilename)
        );
        assertThat(output).contains(logs);
        assertThat(exception.getMessage()).contains("python скрипт, сообщение - ");
        mocked.close();
    }
}
