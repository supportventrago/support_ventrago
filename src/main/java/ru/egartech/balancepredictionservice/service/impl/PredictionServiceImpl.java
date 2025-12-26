package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.exception.ExternalCommandException;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.service.FileService;
import ru.egartech.balancepredictionservice.service.PredictionService;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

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
    @Value("${application.python.timeout-seconds:240}")
    private int timeoutSeconds;

    private final FileService fileService;
    private final BalanceMapper balanceMapper;

    @Override
    public long createPrediction(List<BalanceMetricDto> balanceDtos,
                                 List<ProductionCalendarDto> productionCalendarDtoList,
                                 LocalDateTime startPredictionInterval) {
        log.debug("Начало работы метода createPrediction() сервиса PredictionServiceImpl");
        String commandInputBalanceDataFilename = fileService.writeToCsvFileBalanceList(balanceDtos);
        String commandInputCalendarDataFilename =
                fileService.writeToCsvFilePredictionCalendarList(productionCalendarDtoList, startPredictionInterval);
        log.info("Вызов python скрипта следующей командой: {} {} {} {}",
                command, scriptName, commandInputBalanceDataFilename, commandInputCalendarDataFilename);
        long predictValue;
        try {
            ProcessBuilder processBuilder =
                    new ProcessBuilder(command, scriptName, commandInputBalanceDataFilename, commandInputCalendarDataFilename);
            processBuilder.directory(new File(scriptFolder));
            Process process = processBuilder.start();

            List<String> stdoutLines = new ArrayList<>();
            List<String> stderrLines = new ArrayList<>();

            Thread out = new Thread(() -> {
                try (InputStream inputStream = process.getInputStream();
                     BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        stdoutLines.add(line);
                    }
                } catch (IOException e) {
                    throw new ExternalCommandException("Ошибка чтения stdout python скрипта: " + e.getMessage());
                }
            });
            Thread err = new Thread(() -> {
                try (InputStream inputStream = process.getErrorStream();
                     BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        stderrLines.add(line);
                    }
                } catch (IOException e) {
                    throw new ExternalCommandException("Ошибка чтения stderr python скрипта: " + e.getMessage());
                }
            });
            out.start();
            err.start();
            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);

            out.join(3000);
            err.join(3000);

            if (!finished) {
                process.destroyForcibly();
                throw new TimeoutException("Процесс не завершился за " + timeoutSeconds + " секунд");
            }
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                String errors = String.join("\n", stderrLines);
                log.error("Скрипт завершился с кодом ошибки: {}. stderr:\n{}", exitCode, errors);
                throw new ExternalCommandException(
                        String.format("Скрипт завершился с ошибкой. Код: %d\nОшибки:\n%s", exitCode, errors)
                );
            }
            predictValue = processOutput(stdoutLines, stderrLines);
        } catch (IOException e) {
            throw new ExternalCommandException("python скрипт, сообщение - " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExternalCommandException("Выполнение скрипта было принудительно прервано" + e.getMessage());
        } catch (TimeoutException e) {
            throw new ExternalCommandException("Ошибка по таймауту: " + e.getMessage());
        }
        log.debug("Окончание работы метода createPrediction() сервиса PredictionServiceImpl");
        return predictValue;
    }

    private long processOutput(List<String> rowData,
                               List<String> errorRowData) {
        if (!rowData.isEmpty()) {
            String rowDataString = rowData.stream()
                    .reduce((str1, str2) -> String.join(",\n", str1, str2))
                    .orElse("");
            log.info("Логи python скрипта:\n{}", rowDataString);
            return balanceMapper.mapListStringToLong(rowData);
        }
        if (!errorRowData.isEmpty()) {
            String errors = String.join("\n", errorRowData);
            log.error("Errors: {}", errors);
        }
        return 0;
    }
}
