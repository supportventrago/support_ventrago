package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.exception.ExternalCommandException;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.service.FileService;
import ru.egartech.balancepredictionservice.service.PredictionService;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PredictionServiceImpl implements PredictionService {

    @Value("${application.python.command}")
    private String command;
    @Value("${application.python.script-name}")
    private String scriptName;
    @Value("${application.python.source-file-path}")
    private String scriptFolder;

    private final FileService fileService;
    private final BalanceMapper balanceMapper;

    @Override
    public BalanceDto createPrediction(List<BalanceMetricDto> balanceDtos,
                                       List<ProductionCalendarDto> productionCalendarDtoList,
                                       LocalDateTime startPredictionInterval) {
        log.debug("Начало работы метода createPrediction() сервиса PredictionServiceImpl");
        String commandInputBalanceDataFilename = fileService.writeToCsvFileBalanceList(balanceDtos);
        String commandInputCalendarDataFilename =
                fileService.writeToCsvFilePredictionCalendarList(productionCalendarDtoList, startPredictionInterval);
        log.debug("Вызов python скрипта следующей командой: {} {} {} {}",
                command, scriptName, commandInputBalanceDataFilename, commandInputCalendarDataFilename);
        BalanceDto balance;
        try {
            ProcessBuilder processBuilder =
                    new ProcessBuilder(command, scriptName, commandInputBalanceDataFilename, commandInputCalendarDataFilename);
            processBuilder.directory(new File(scriptFolder));
            Process process = processBuilder.start();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            List<String> rowData = bufferedReader.lines().toList();
            String rowDataString = rowData.stream()
                    .reduce((str1, str2) -> String.join(",\n", str1, str2))
                    .orElse("");
            log.debug("Логи python скрипта:\n{}", rowDataString);
            balance = balanceMapper.mapListStringToPredictionDto(rowData);
            log.debug("Обработанные данные от python скрипта: {}", balance);
        } catch (IOException e) {
            throw new ExternalCommandException("python скрипт, сообщение - " + e.getMessage());
        }
        log.debug("Окончание работы метода createPrediction() сервиса PredictionServiceImpl");
        return balance;
    }
}
