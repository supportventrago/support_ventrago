package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.exception.FileException;
import ru.egartech.balancepredictionservice.mapper.FileMapper;
import ru.egartech.balancepredictionservice.service.FileService;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final String TITLE = "Time,Value";
    private static final String SLASH = "/";
    private static final String HYPHEN = "-";
    private static final String EXTENSION = ".csv";

    @Value("${application.python.source-file-path}")
    private String csvFilePath;
    @Value("${application.python.csv-file-name-without-extension}")
    private String csvFileName;

    private final FileMapper fileMapper;

    @Override
    public String writeToCsvFile(List<BalanceMetricDto> balanceList) {
        String csvFullFileName = String.join("", csvFileName + HYPHEN + UUID.randomUUID() + EXTENSION);
        String fullPath = csvFilePath + SLASH + csvFullFileName;
        log.debug("Начат процесс сохранения данных в csv файл по пути {}", fullPath);
        File csvOutputFile = new File(fullPath);
        try (PrintWriter pw = new PrintWriter(csvOutputFile)) {
            pw.println(TITLE);
            balanceList.stream()
                    .map(fileMapper::mapMetricDtoToStringCsv)
                    .forEach(pw::println);
        } catch (FileNotFoundException e) {
            throw new FileException("Не найден csv файл по пути " + fullPath);
        }
        log.debug("Данные в файл {} файл успешно сохранены", fullPath);
        return csvFullFileName;
    }
}
