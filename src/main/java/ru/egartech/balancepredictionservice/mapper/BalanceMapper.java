package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.PredictDto;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;
import ru.egartech.balancepredictionservice.entity.BalanceEntity;
import ru.egartech.balancepredictionservice.exception.ExternalCommandException;
import ru.egartech.balancepredictionservice.model.balance.BalanceModel;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = { DateTimeMapper.class })
public interface BalanceMapper {

    String OUTPUT_CURRENT_BALANCE = "outputCurrentBalance";
    String OUTPUT_PREDICTION_BALANCE = "outputPredictionBalance";
    String OUTPUT_DELTA = "outputDelta";
    String OUTPUT_COUNT_HOURS_PREDICTION = "outputCountHoursPrediction";
    String OUTPUT_STATUS = "outputStatus";
    String OUTPUT_PRECISION = "outputPrecision";
    List<String> searchKeys = List.of(
            OUTPUT_CURRENT_BALANCE,
            OUTPUT_PREDICTION_BALANCE,
            OUTPUT_DELTA,
            OUTPUT_COUNT_HOURS_PREDICTION,
            OUTPUT_STATUS,
            OUTPUT_PRECISION);
    String REGEX = "=";
    String NEW_LINE_SYMBOL = "\n";

    List<BalanceMetricDto> mapModelListToDtoList(List<BalanceModel> balanceModels);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "time", source = "time")
    @Mapping(target = "value", source = "value")
    BalanceMetricDto mapModelToDto(BalanceModel model);

    BalanceDto mapEntityToDto(BalanceEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "timestamp", ignore = true)
    BalanceEntity mapDtoToEntity(BalanceDto dto);

    default BalanceDto mapListStringToBalanceDto(List<String> rowData) {
        Map<String, String> keyValueMap = rowData.stream()
                .map(kv -> kv.split(REGEX))
                .filter(kvArray -> kvArray.length == 2)
                .filter(kvArray -> searchKeys.stream().anyMatch(kv -> kv.equals(kvArray[0])))
                .collect(Collectors.toMap(kv -> kv[0], kv -> kv[1]));
        String rowDataString = rowData.stream()
                .reduce((str1, str2) -> String.join(NEW_LINE_SYMBOL, str1, str2))
                .orElse("");
        if(keyValueMap.isEmpty()) {
            throw new ExternalCommandException("python скрипт отработал некорректно. Логи скрипта:\n" + rowDataString);
        }
        BalanceDto balance = new BalanceDto();
        balance.setCurrentBalance(Long.parseLong(keyValueMap.get(OUTPUT_CURRENT_BALANCE)));
        balance.setPredictionBalance(Long.parseLong(keyValueMap.get(OUTPUT_PREDICTION_BALANCE)));
        balance.setBalanceReplenishment(Long.parseLong(keyValueMap.get(OUTPUT_DELTA)));
        balance.setCountHoursPrediction(Integer.parseInt(keyValueMap.get(OUTPUT_COUNT_HOURS_PREDICTION)));
        balance.setPredictionStatus(PredictionStatus.valueOf(keyValueMap.get(OUTPUT_STATUS)));
        balance.setPrecisionPercentage(Integer.valueOf(keyValueMap.get(OUTPUT_PRECISION)));
        return balance;
    }

    default PredictDto mapListStringToPredictDto(List<String> rowData) {
        Map<String, String> keyValueMap = rowData.stream()
                .map(kv -> kv.split(REGEX))
                .filter(kvArray -> kvArray.length == 2)
                .filter(kvArray -> searchKeys.stream().anyMatch(kv -> kv.equals(kvArray[0])))
                .collect(Collectors.toMap(kv -> kv[0], kv -> kv[1]));
        String rowDataString = rowData.stream()
                .reduce((str1, str2) -> String.join(NEW_LINE_SYMBOL, str1, str2))
                .orElse("");
        if(keyValueMap.isEmpty()) {
            throw new ExternalCommandException("python скрипт отработал некорректно. Логи скрипта:\n" + rowDataString);
        }
        PredictDto predict = new PredictDto();
        predict.setLastMetricValue(Long.parseLong(keyValueMap.get(OUTPUT_CURRENT_BALANCE)));
        predict.setLastPredictionValue(Long.parseLong(keyValueMap.get(OUTPUT_PREDICTION_BALANCE)));
        return predict;
    }
}
