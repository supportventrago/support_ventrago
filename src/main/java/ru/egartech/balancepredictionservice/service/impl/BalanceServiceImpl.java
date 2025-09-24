package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.egartech.balancepredictionservice.client.BalanceServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.PredictDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;
import ru.egartech.balancepredictionservice.entity.BalanceEntity;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.model.balance.CurrentBalanceModel;
import ru.egartech.balancepredictionservice.repository.BalanceRepository;
import ru.egartech.balancepredictionservice.service.BalanceService;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    @Value("${application.business-logic.prediction-balance.thresh-hold}")
    private long threshHold;

    private final BalanceServiceClient balanceServiceClient;
    private final BalanceMapper balanceMapper;
    private final BalanceRepository balanceRepository;

    @Override
    public Long getCurrentBalanceFromExternalService(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода getCurrentBalanceFromExternalService() сервиса MetricsServiceImpl");
        CurrentBalanceModel currentBalance = balanceServiceClient.getCurrentBalance(balanceProvider);
        log.debug("Окончание работы метода getCurrentBalanceFromExternalService() сервиса MetricsServiceImpl");
        return currentBalance.getCurrentBalance().multiply(BigDecimal.valueOf(100)).longValue();
    }

    @Override
    @Transactional
    public void saveBalance(BalanceDto balanceDto) {
        log.debug("Начало сохранения баланса в БД, баланс: {}", balanceDto);
        BalanceEntity balanceEntity = balanceMapper.mapDtoToEntity(balanceDto);
        balanceRepository.save(balanceEntity);
        log.debug("Окончание сохранения баланса в БД");
    }

    @Override
    public BalanceDto calculateBalance(BalanceProvider balanceProvider, long currentBalance, PredictDto predict) {
        BalanceDto balance = new BalanceDto();
        balance.setBalanceProvider(balanceProvider);
        balance.setPrecisionPercentage(80);
        long sumDownBalance = Math.abs(Math.abs(predict.getLastMetricValue()) - Math.abs(predict.getLastPredictionValue()));
        balance.setCurrentBalance(currentBalance);
        balance.setPredictionBalance(currentBalance - sumDownBalance);
        boolean isUpBalance = currentBalance - sumDownBalance - threshHold < 0;
        if (isUpBalance) {
            balance.setBalanceReplenishment(sumDownBalance - currentBalance + threshHold);
            balance.setPredictionStatus(PredictionStatus.UP_BALANCE);
        } else {
            balance.setBalanceReplenishment(0L);
            balance.setPredictionStatus(PredictionStatus.NOTHING);
        }
        balance.setIdempotencyKey(UUID.randomUUID().toString());
        log.info("Баланс = {}", balance);
        return balance;
    }
}
