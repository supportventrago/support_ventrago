package ru.egartech.balancepredictionservice.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.exception.FileException;
import ru.egartech.balancepredictionservice.mapper.FileMapper;
import ru.egartech.balancepredictionservice.service.impl.FileServiceImpl;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
public class FileServiceTest {

    private static final String CSV_FILE_NAME = "balance-metrics";
    private static final String TITLE = "Time,Value";

    @Mock
    private FileMapper fileMapper;
    @Spy
    @InjectMocks
    private FileServiceImpl fileService;

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void writeToCsvFileBalanceList_happyPath(CapturedOutput output) {
        when(fileMapper.mapBalanceDtoListToStringCsvList(any())).thenReturn(List.of());
        doReturn("").when(fileService).printToCsv(any(), any(), anyList());

        fileService.writeToCsvFileBalanceList(anyList());

        verify(fileMapper, times(1)).mapBalanceDtoListToStringCsvList(anyList());
        verify(fileService, times(1)).printToCsv(any(), any(), anyList());
        List<String> logs = List.of(
                "Начат процесс сохранения списка метрик баланса"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void writeToCsvFilePredictionCalendarList_happyPath(CapturedOutput output) {
        when(fileMapper.mapCalendarDtoListToStringCsvList(any(), any(), anyInt(), anyInt())).thenReturn(List.of());
        doReturn("").when(fileService).printToCsv(any(), any(), anyList());

        fileService.writeToCsvFilePredictionCalendarList(anyList(), any());

        verify(fileMapper, times(1)).mapCalendarDtoListToStringCsvList(anyList(), any(), anyInt(), anyInt());
        verify(fileService, times(1)).printToCsv(any(), any(), anyList());
        List<String> logs = List.of(
                "Начат процесс сохранения списка коэффициентов прогноза"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void printToCsv_happyPath(CapturedOutput output) {
        String CSV_FILE_PATH = "./src/main/resources/scripts";
        ReflectionTestUtils.setField(fileService, "csvFilePath", CSV_FILE_PATH);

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
        List<String> stringBodyList = metricDtos.stream()
                .map(metricDto -> {
                    String time = metricDto.getTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    String value = metricDto.getValue().toString();
                    return String.join(",", time, value);
                })
                .toList();
        String expectedBodyCsvFile = TITLE + "\n" + stringBodyList.stream()
                .reduce((s, s2) -> String.join("\n", s, s2))
                .orElse("");

        String fullFilename = fileService.printToCsv(CSV_FILE_NAME, TITLE, stringBodyList);

        String fullPath = CSV_FILE_PATH + "/" + fullFilename;
        String actualBodyCsvFile = "";
        try (BufferedReader br = new BufferedReader(new FileReader(fullPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                actualBodyCsvFile = String.join("\n", actualBodyCsvFile, line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        boolean isDelete = FileUtils.deleteQuietly(FileUtils.getFile(fullPath));

        assertTrue(actualBodyCsvFile.contains(expectedBodyCsvFile));
        assertTrue(isDelete);

        List<String> logs = List.of(
                "Начат процесс сохранения данных в csv файл по пути " + fullPath,
                "Данные в файл " + fullPath + " файл успешно сохранены"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void printToCsv_fileNotFound(CapturedOutput output) {
        String CSV_FILE_NAME = "balance-metrics";
        String NOT_CORRECT_CSV_FILE_PATH = "./src/main/resources/scripts1";
        String fullPath = NOT_CORRECT_CSV_FILE_PATH + "/" + CSV_FILE_NAME;
        String expectedMessage = "Не найден csv файл по пути " + fullPath;

        List<String> metricDtos = List.of();
        ReflectionTestUtils.setField(fileService, "csvFilePath", NOT_CORRECT_CSV_FILE_PATH);

        Exception exception = assertThrows(
                FileException.class,
                () -> fileService.printToCsv(CSV_FILE_NAME, TITLE, metricDtos));

        assertTrue(exception.getMessage().contains(expectedMessage));
        List<String> logs = List.of(
                "Начат процесс сохранения данных в csv файл по пути " + fullPath
        );
        assertThat(output).contains(logs);
    }
}
