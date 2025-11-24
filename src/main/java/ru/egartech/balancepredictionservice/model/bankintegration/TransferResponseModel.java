package ru.egartech.balancepredictionservice.model.bankintegration;

import lombok.Data;
import lombok.ToString;

import java.util.UUID;

@Data
@ToString
public class TransferResponseModel {
    private UUID externalId;
    private BankStatus bankStatus;
}
