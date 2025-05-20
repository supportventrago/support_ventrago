package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.Mapper;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Mapper(componentModel = "spring")
public interface FileMapper {

    String PATTERN_DATE_TIME = "yyyy-MM-dd HH:mm:ss";

    default List<String> mapCalendarDtoListToStringCsvList(List<ProductionCalendarDto> productionCalendarDtoList,
                                                           LocalDateTime startPredictionInterval,
                                                           int step) {
        LocalDateTime iterator = startPredictionInterval;
        LocalDate endDate = productionCalendarDtoList.stream()
                .max(Comparator.comparing(ProductionCalendarDto::getDate))
                .orElseThrow()
                .getDate();
        LocalDateTime endTime = LocalDateTime.of(endDate, iterator.toLocalTime());
        List<String> resultList = new ArrayList<>();
        while (iterator.isBefore(endTime)) {
            for (ProductionCalendarDto productionCalendarDto : productionCalendarDtoList) {
                if (productionCalendarDto.getDate().equals(iterator.toLocalDate())) {
                    resultList.add(this.mapCalendarDtoToStringCsv(iterator, productionCalendarDto.getRiskCoefficient()));
                }
            }
            iterator = iterator.plusSeconds(step);
        }
        return resultList;
    }

    default String mapCalendarDtoToStringCsv(LocalDateTime time, BigDecimal riskCoefficient) {
        String timeStr = time.format(DateTimeFormatter.ofPattern(PATTERN_DATE_TIME));
        String riskCoefficientStr = riskCoefficient.toString();
        return Stream.of(timeStr, riskCoefficientStr)
                .map(this::escapeSpecialCharacters)
                .collect(Collectors.joining(","));
    }

    List<String> mapBalanceDtoListToStringCsvList(List<BalanceMetricDto> metricDtoList);

    default String mapBalanceDtoToStringCsv(BalanceMetricDto metricDto) {
        String time = metricDto.getTime().format(DateTimeFormatter.ofPattern(PATTERN_DATE_TIME));
        String value = metricDto.getValue().toString();
        String riskCoefficient = metricDto.getRiskCoefficient().toString();
        return Stream.of(time, value, riskCoefficient)
                .map(this::escapeSpecialCharacters)
                .collect(Collectors.joining(","));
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
