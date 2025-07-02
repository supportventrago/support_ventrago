package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.exception.FileException;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.mapper.FileMapper;
import ru.egartech.balancepredictionservice.service.FileService;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final String SLASH = "/";
    private static final String HYPHEN = "-";
    private static final String EXTENSION = ".csv";

    private static final String BALANCE_TITLE = "Time,Value,RiskCoefficient";
    private static final String BALANCE_FILE_NAME = "balance-metrics";
    private static final String CALENDAR_TITLE = "Time,RiskCoefficient";
    private static final String CALENDAR_FILE_NAME = "forecast-metrics";

    @Value("${application.python.source-file-path}")
    private String csvFilePath;

    @Value("${application.external-service.balance-service.step-for-selection}")
    private int step;
    @Value("${application.business-logic.prediction-balance.period-prediction}")
    private int periodPrediction;

    private final FileMapper fileMapper;
    private final BalanceMapper balanceMapper;

    @Override
    public String writeToCsvFileBalanceList(List<BalanceMetricDto> writeOffMetricList) {
        log.info("Начат процесс сохранения списка метрик баланса");
        List<BalanceMetricDto> metricsWithoutUpBalance = createMetricsWithoutUpBalance(writeOffMetricList);
        return printToCsv(BALANCE_FILE_NAME, BALANCE_TITLE, fileMapper.mapBalanceDtoListToStringCsvList(metricsWithoutUpBalance));
    }

    @Override
    public String writeToCsvFilePredictionCalendarList(List<ProductionCalendarDto> calendarList,
                                                       LocalDateTime startPredictionInterval) {
        log.info("Начат процесс сохранения списка коэффициентов прогноза");
        List<String> stringList = fileMapper.mapCalendarDtoListToStringCsvList(calendarList, startPredictionInterval, step, periodPrediction);
        return printToCsv(CALENDAR_FILE_NAME, CALENDAR_TITLE, stringList);
    }

    public String printToCsv(String filename, String title, List<String> stringList) {
        String csvFullFileName = String.join("", filename + HYPHEN + UUID.randomUUID() + EXTENSION);
        String fullPath = csvFilePath + SLASH + csvFullFileName;
        log.info("Начат процесс сохранения данных в csv файл по пути {}", fullPath);
        File csvOutputFile = new File(fullPath);
        try (PrintWriter pw = new PrintWriter(csvOutputFile)) {
            pw.println(title);
            stringList.forEach(pw::println);
        } catch (FileNotFoundException e) {
            throw new FileException("Не найден csv файл по пути " + fullPath);
        }
        log.info("Данные в файл {} файл успешно сохранены", fullPath);
        return csvFullFileName;
    }

    public List<BalanceMetricDto> createMetricsWithoutUpBalance(List<BalanceMetricDto> writeOffMetrics) {
        AtomicLong balance = new AtomicLong(0);
        return writeOffMetrics.stream()
                .map(writeOffMetric -> {
                    balance.set(balance.get() - writeOffMetric.getValue());
                    return balanceMapper.mapWriteOffMetricToBalanceMetricWithoutUpBalance(writeOffMetric, balance.get());
                })
                .toList();
    }
}
