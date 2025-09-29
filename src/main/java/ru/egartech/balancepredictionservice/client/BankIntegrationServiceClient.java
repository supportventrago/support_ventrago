package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.bankintegration.TransferRequestModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferResponseModel;

import java.util.UUID;

public interface BankIntegrationServiceClient {
    TransferResponseModel createTransfer(TransferRequestModel model);
    TransferResponseModel getTransferById(UUID id);
}
