package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.bankintegration.TransferRequestModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferResponseModel;

public interface BankIntegrationServiceClient {
    TransferResponseModel sendAccountReplenishment(TransferRequestModel model);
}
