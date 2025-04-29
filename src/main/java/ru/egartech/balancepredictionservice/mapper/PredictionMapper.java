package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.Mapper;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;
import ru.egartech.balancepredictionservice.exception.ExternalCommandException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface PredictionMapper {

    String OUTPUT_CURRENT_BALANCE = "outputCurrentBalance";
    String OUTPUT_PREDICTION_BALANCE = "outputPredictionBalance";
    String OUTPUT_DELTA = "outputDelta";
    String OUTPUT_STATUS = "outputStatus";
    String OUTPUT_PRECISION = "outputPrecision";
    String REGEX = "=";
    List<String> searchKeys = List.of(OUTPUT_CURRENT_BALANCE, OUTPUT_PREDICTION_BALANCE, OUTPUT_DELTA, OUTPUT_STATUS, OUTPUT_PRECISION);

    default PredictionDto mapListStringToPredictionDto(List<String> rowData) {
        Map<String, String> keyValueMap = rowData.stream()
                .map(kv -> kv.split(REGEX))
                .filter(kvArray -> kvArray.length == 2)
                .filter(kvArray -> searchKeys.stream().anyMatch(kv -> kv.equals(kvArray[0])))
                .collect(Collectors.toMap(kv -> kv[0], kv -> kv[1]));
        String rowDataString = rowData.stream()
                .reduce((str1, str2) -> String.join(",\n", str1, str2))
                .orElse("");
        if(keyValueMap.isEmpty()) {
            throw new ExternalCommandException("python скрипт отработал некорректно. Логи скрипта:\n" + rowDataString);
        }
        PredictionDto prediction = new PredictionDto();
        prediction.setCurrentBalance(BigDecimal.valueOf(Long.parseLong(keyValueMap.get(OUTPUT_CURRENT_BALANCE)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        prediction.setPredictionBalance(BigDecimal.valueOf(Long.parseLong(keyValueMap.get(OUTPUT_PREDICTION_BALANCE)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        prediction.setDelta(BigDecimal.valueOf(Long.parseLong(keyValueMap.get(OUTPUT_DELTA)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        prediction.setStatus(PredictionStatus.valueOf(keyValueMap.get(OUTPUT_STATUS)));
        prediction.setPrecision(Integer.valueOf(keyValueMap.get(OUTPUT_PRECISION)));
        return prediction;
    }
}
