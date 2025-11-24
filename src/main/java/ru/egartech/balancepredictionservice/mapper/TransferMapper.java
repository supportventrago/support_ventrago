package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ValueMapping;
import ru.egartech.balancepredictionservice.dto.enumeration.TransferStatus;
import ru.egartech.balancepredictionservice.entity.TransferEntity;
import ru.egartech.balancepredictionservice.model.bankintegration.BankStatus;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferRequestModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferResponseModel;

@Mapper(componentModel = "spring", uses = { SupportMapper.class })
public interface TransferMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "amount", source = "amount")
    TransferRequestModel mapEntityToTransferRequestModel(TransferEntity entity);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "transferId", source = "model.externalId")
    @Mapping(target = "status", source = "model.bankStatus")
    void mergeEntityWithTransferResponseModel(@MappingTarget TransferEntity transfer, TransferResponseModel model);

    @ValueMapping(target = "CREATED", source = "CREATED")
    @ValueMapping(target = "CREATED", source = "PENDING")
    @ValueMapping(target = "COMPLETED", source = "COMPLETED")
    @ValueMapping(target = "FAILED", source = "FAILED")
    @ValueMapping(target = "FAILED", source = "REJECTED")
    BankStatus mapTransferStatusEnumToBankStatusEnum(TransferStatus status);

    @ValueMapping(target = "CREATED", source = "CREATED")
    @ValueMapping(target = "COMPLETED", source = "COMPLETED")
    @ValueMapping(target = "FAILED", source = "FAILED")
    TransferStatus mapBankStatusEnumToTransferStatusEnum(BankStatus status);
}

