package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.entity.BalanceEntity;
import ru.egartech.balancepredictionservice.exception.ExternalCommandException;
import ru.egartech.balancepredictionservice.model.web.BalanceResponseModel;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = { SupportMapper.class })
public interface BalanceMapper {

    String SUM_PREDICTION_VALUE = "sumPredictionValue";
    List<String> searchKeys = List.of(
            SUM_PREDICTION_VALUE);
    String REGEX = "=";
    String NEW_LINE_SYMBOL = "\n";

    @Mapping(target = "transfer", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "timestamp", ignore = true)
    BalanceEntity mapDtoToEntity(BalanceDto dto);

    default long mapListStringToLong(List<String> rowData) {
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
        return Long.parseLong(keyValueMap.get(SUM_PREDICTION_VALUE));
    }

    BalanceResponseModel mapBalanceDtoToBalanceResponseModel(BalanceDto balance);
}
