package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.egartech.balancepredictionservice.entity.TransferEntity;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferRequestModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferResponseModel;

@Mapper(componentModel = "spring", uses = { SupportMapper.class })
public interface TransferMapper {

    TransferRequestModel mapEntityToTransferRequestModel(TransferEntity entity);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "transferId", source = "model.id")
    @Mapping(target = "status", source = "model.status")
    void mergeEntityWithTransferResponseModel(@MappingTarget TransferEntity transfer, TransferResponseModel model);

}

