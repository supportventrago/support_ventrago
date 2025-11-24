package ru.egartech.balancepredictionservice.model.bankintegration;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class TransferStatusResponseModel {
    private BankStatus bankStatus;
    private String bankComment;
}
