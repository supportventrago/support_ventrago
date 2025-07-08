package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.PredictDto;
import ru.egartech.balancepredictionservice.entity.BalanceEntity;
import ru.egartech.balancepredictionservice.exception.ExternalCommandException;
import ru.egartech.balancepredictionservice.model.balance.MetricModel;
import ru.egartech.balancepredictionservice.model.web.BalanceResponseModel;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = { DateTimeMapper.class })
public interface BalanceMapper {

    String LAST_PREDICTION_VALUE = "lastMetricValue";
    String LAST_METRIC_VALUE = "lastPredictionValue";
    List<String> searchKeys = List.of(
            LAST_PREDICTION_VALUE,
            LAST_METRIC_VALUE);
    String REGEX = "=";
    String NEW_LINE_SYMBOL = "\n";

    List<BalanceMetricDto> mapModelListToDtoList(List<MetricModel> balanceModels);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "time", source = "time")
    @Mapping(target = "value", source = "value")
    BalanceMetricDto mapModelToDto(MetricModel model);

    BalanceDto mapEntityToDto(BalanceEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "timestamp", ignore = true)
    BalanceEntity mapDtoToEntity(BalanceDto dto);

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
        predict.setLastMetricValue(Long.parseLong(keyValueMap.get(LAST_METRIC_VALUE)));
        predict.setLastPredictionValue(Long.parseLong(keyValueMap.get(LAST_PREDICTION_VALUE)));
        return predict;
    }

    @Mapping(target = "time", source = "writeOffMetric.time")
    @Mapping(target = "riskCoefficient", source = "writeOffMetric.riskCoefficient")
    @Mapping(target = "value", source = "balance")
    BalanceMetricDto mapWriteOffMetricToBalanceMetricWithoutUpBalance(BalanceMetricDto writeOffMetric, long balance);

    BalanceResponseModel mapBalanceDtoToBalanceResponseModel(BalanceDto balance);
}
