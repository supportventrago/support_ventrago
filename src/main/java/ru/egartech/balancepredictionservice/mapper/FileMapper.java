package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.Mapper;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;

import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Mapper(componentModel = "spring")
public interface FileMapper {

    String PATTERN = "yyyy-MM-dd HH:mm:ss";

    default String mapMetricDtoToStringCsv(BalanceMetricDto metricDto) {
        String time = metricDto.getTime().format(DateTimeFormatter.ofPattern(PATTERN));
        String value = metricDto.getValue().toString();
        return Stream.of(time, value).map(this::escapeSpecialCharacters).collect(Collectors.joining(","));
    }

    private String escapeSpecialCharacters(String data) {
        if (Objects.isNull(data)) {
            throw new IllegalArgumentException("Входящая строка не должна быть null");
        }
        String escapedData = data.replaceAll("\\R", " ");
        if (escapedData.contains(",") || escapedData.contains("\"") || escapedData.contains("'")) {
            escapedData = escapedData.replace("\"", "\"\"");
            escapedData = "\"" + escapedData + "\"";
        }
        return escapedData;
    }
}
