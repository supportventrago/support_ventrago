package ru.egartech.balancepredictionservice.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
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

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith({MockitoExtension.class})
public class FileServiceTest {

    @Spy
    private FileMapper fileMapper;
    @InjectMocks
    private FileServiceImpl fileService;

    @Test
    @Disabled
    void writeToCsvFile_happyPath() {
        String CSV_FILE_NAME = "balance-metrics";
        String CSV_FILE_PATH = "./src/main/resources/scripts";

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
        int expectedCountExecuteFileMapper = metricDtos.size();
        String expectedBodyCsvFile = "Time,Value\n" + metricDtos.stream()
                .map(metricDto -> {
                    String time = metricDto.getTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    String value = metricDto.getValue().toString();
                    return String.join(",", time, value);
                })
                .reduce((s, s2) -> String.join("\n", s, s2))
                .orElse("");
        ReflectionTestUtils.setField(fileService, "csvFileName", CSV_FILE_NAME);
        ReflectionTestUtils.setField(fileService, "csvFilePath", CSV_FILE_PATH);

        fileService.writeToCsvFile(metricDtos);

        String actualBodyCsvFile = "";
        try (BufferedReader br = new BufferedReader(new FileReader(CSV_FILE_PATH + "/" + CSV_FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                actualBodyCsvFile = String.join("\n", actualBodyCsvFile, line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        verify(fileMapper, times(expectedCountExecuteFileMapper)).mapMetricDtoToStringCsv(any());
        assertTrue(actualBodyCsvFile.contains(expectedBodyCsvFile));
    }

    @Test
    void writeToCsvFile_fileNotFound() {
        String CSV_FILE_NAME = "balance-metrics.csv";
        String NOT_CORRECT_CSV_FILE_PATH = "./src/main/resources/scripts1";
        String expectedMessage = "Не найден csv файл по пути " + NOT_CORRECT_CSV_FILE_PATH + "/" + CSV_FILE_NAME;

        List<BalanceMetricDto> metricDtos = List.of();
        ReflectionTestUtils.setField(fileService, "csvFileName", CSV_FILE_NAME);
        ReflectionTestUtils.setField(fileService, "csvFilePath", NOT_CORRECT_CSV_FILE_PATH);

        Exception exception = assertThrows(
                FileException.class,
                () -> fileService.writeToCsvFile(metricDtos));

        assertTrue(exception.getMessage().contains(expectedMessage));
    }

//    @ParameterizedTest
//    @ValueSource(strings = {"accept", "reject"})
//    void test2(String result, CapturedOutput output) {
//
//    }
}
