package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.egartech.balancepredictionservice.client.BankIntegrationServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.enumeration.AccountType;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.TransferStatus;
import ru.egartech.balancepredictionservice.entity.TransferEntity;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.mapper.TransferMapper;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferRequestModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferResponseModel;
import ru.egartech.balancepredictionservice.model.bankintegration.TransferStatusResponseModel;
import ru.egartech.balancepredictionservice.repository.TransferRepository;
import ru.egartech.balancepredictionservice.service.BankIntegrationService;
import ru.egartech.balancepredictionservice.utils.CustomMetricRegistry;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankIntegrationServiceImpl implements BankIntegrationService {

    private final TransferRepository transferRepository;
    private final BankIntegrationServiceClient bankIntegrationServiceClient;
    private final BalanceMapper balanceMapper;
    private final TransferMapper transferMapper;
    private final CustomMetricRegistry metricRegistry;

    @Override
    public void createTransfer(BalanceDto balanceDto) {
        log.debug("Начало работы метода createTransfer() сервиса BankIntegrationService");
        TransferEntity transferEntity = new TransferEntity();
        transferEntity.setBalanceProvider(balanceDto.getBalanceProvider());
        transferEntity.setFrom(AccountType.MAIN_ACCOUNT);
        transferEntity.setTo(AccountType.OPERATION_ACCOUNT);
        transferEntity.setAmount(balanceDto.getBalanceReplenishment());
        transferEntity.setStatus(TransferStatus.CREATED);
        transferEntity.setIdempotencyKey(UUID.randomUUID().toString());
        transferEntity.setPredictedBalance(balanceMapper.mapDtoToEntity(balanceDto));
        transferRepository.save(transferEntity);
        TransferRequestModel request = transferMapper.mapEntityToTransferRequestModel(transferEntity);
        TransferResponseModel response = bankIntegrationServiceClient.createTransfer(request);
        transferMapper.mergeEntityWithTransferResponseModel(transferEntity, response);
        transferRepository.save(transferEntity);
        log.debug("Окончание работы метода createTransfer() сервиса BankIntegrationService");
    }

    @Override
    @Transactional
    public void checkTransferStatus(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода checkTransferStatus() сервиса BankIntegrationService");
        log.info("Получение из БД списка трансферов со статусом {} (ожидание подтверждения перевода)",
                TransferStatus.PENDING );
        List<TransferEntity> transfers =
                transferRepository.findAllByParams(balanceProvider, List.of(TransferStatus.PENDING));
        if (!transfers.isEmpty()) {
            transfers.forEach(transfer -> {
                TransferStatusResponseModel model =
                        bankIntegrationServiceClient.getTransferByTransactionId(transfer.getTransferId());
                TransferStatus transferStatus =
                        transferMapper.mapBankStatusEnumToTransferStatusEnum(model.getBankStatus());
                transfer.setStatus(transferStatus);
                if (List.of(TransferStatus.FAILED, TransferStatus.REJECTED).contains(transferStatus)) {
                    metricRegistry.incrementUnsuccessfulReplenishmentOperation();
                }
                if (TransferStatus.COMPLETED.equals(transferStatus)) {
                    metricRegistry.incrementSuccessfulReplenishmentOperation();
                    metricRegistry.setSuccessfulSumReplenishmentOperation(transfer.getAmount());
                }
            });
            transferRepository.saveAll(transfers);
            log.info("Произведено обновление статуса у {} трансфера(ов)", transfers.size());
        } else {
            log.info("В БД отсутствуют трансферы со статусом {}", TransferStatus.PENDING);
        }
        log.debug("Окончание работы метода checkTransferStatus() сервиса BankIntegrationService");
    }

    @Override
    public String testTransferIntegrationCreateTransfer(BigDecimal amount) {
            TransferRequestModel request = new TransferRequestModel();
            request.setAmount(amount);
            return bankIntegrationServiceClient.createTransfer(request).toString();
    }

    @Override
    public String testTransferIntegrationGetStatus(UUID transferId) {
        return bankIntegrationServiceClient.getTransferByTransactionId(transferId).toString();
    }
}
