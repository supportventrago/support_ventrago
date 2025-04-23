package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.egartech.balancepredictionservice.dto.WorkingTimeIntervalDto;
import ru.egartech.balancepredictionservice.model.calendar.WorkingTimeIntervalModel;

import java.util.List;

@Mapper(componentModel = "spring", uses = { DateTimeMapper.class })
public interface CalendarMapper {

    List<WorkingTimeIntervalDto> mapModelListToDtoList(List<WorkingTimeIntervalModel> balanceModels);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "start", source = "start")
    @Mapping(target = "end", source = "end")
    WorkingTimeIntervalDto mapModelToDto(WorkingTimeIntervalModel balanceModel);
}
