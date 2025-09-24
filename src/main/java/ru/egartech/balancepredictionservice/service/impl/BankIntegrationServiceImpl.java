package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.client.BankIntegrationServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.model.bankintegration.AccountType;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferRequestModel;
import ru.egartech.balancepredictionservice.service.BankIntegrationService;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankIntegrationServiceImpl implements BankIntegrationService {

    private final BankIntegrationServiceClient bankIntegrationServiceClient;

    @Override
    public void sendAccountReplenishment(BalanceDto balanceDto) {
        log.debug("Начало работы метода sendAccountReplenishment() сервиса BankIntegrationService");
        BigDecimal amountReplenishment = BigDecimal.valueOf(balanceDto.getBalanceReplenishment())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        TransferRequestModel request = new TransferRequestModel();
        request.setFrom(AccountType.MAIN_ACCOUNT);
        request.setTo(AccountType.OPERATION_ACCOUNT);
        request.setAmount(amountReplenishment);
        request.setIdempotencyKey(balanceDto.getIdempotencyKey());
        bankIntegrationServiceClient.sendAccountReplenishment(request);
        log.debug("Начало работы метода sendAccountReplenishment() сервиса BankIntegrationService");
    }
}
