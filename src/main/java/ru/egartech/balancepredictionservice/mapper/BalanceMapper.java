package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.model.balance.BalanceModel;

import java.util.List;

@Mapper(componentModel = "spring", uses = { DateTimeMapper.class })
public interface BalanceMapper {

    List<BalanceDto> mapModelListToDtoList(List<BalanceModel> balanceModels);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "time", source = "time")
    @Mapping(target = "value", source = "value")
    BalanceDto mapModelToDto(BalanceModel balanceModel);
}
