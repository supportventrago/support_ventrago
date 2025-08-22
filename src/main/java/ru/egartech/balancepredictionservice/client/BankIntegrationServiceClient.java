package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.bankintegration.AccountReplenishmentModel;

public interface BankIntegrationServiceClient {
    void sendAccountReplenishment(AccountReplenishmentModel model);
}
