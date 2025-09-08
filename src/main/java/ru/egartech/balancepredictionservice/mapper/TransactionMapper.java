package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.Mapper;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.TransactionAggregateDto;
import ru.egartech.balancepredictionservice.dto.TransactionDto;
import ru.egartech.balancepredictionservice.entity.TransactionEntity;
import ru.egartech.balancepredictionservice.model.balance.MetricModel;

import java.util.List;

@Mapper(componentModel = "spring", uses = {SupportMapper.class})
public interface TransactionMapper {

    List<TransactionDto> mapMetricModelListToTransactionDtoList(List<MetricModel> metricModelList);

    TransactionDto mapMetricModelToTransactionDto(MetricModel metricModel);

    List<TransactionEntity> mapTransactionDtoListToTransactionEntityList(List<TransactionDto> transactionDtoList);

    default BalanceMetricDto mapTransactionAggregateDtoToBalanceMetricDto(TransactionAggregateDto aggregateDto) {
        BalanceMetricDto balanceMetricDto = new BalanceMetricDto();
        balanceMetricDto.setTime(aggregateDto.getTime().toLocalDateTime());
        balanceMetricDto.setValue(aggregateDto.getValue().longValue());
        return balanceMetricDto;
    }
}
