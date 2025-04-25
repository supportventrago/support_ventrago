package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.model.balance.BalanceProvider;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;
import ru.egartech.balancepredictionservice.service.BalanceService;
import ru.egartech.balancepredictionservice.service.NotificationService;
import ru.egartech.balancepredictionservice.service.PredictionService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalancePredictionServiceImpl implements BalancePredictionService {

    private final BalanceService balanceService;
    private final PredictionService predictionService;
    private final NotificationService notificationService;

    @Override
    public void balancePrediction(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода balancePrediction() сервиса BalancePredictionService для счета в {}", balanceProvider);

        log.debug("Получение баланса из BalanceService");
        List<BalanceDto> balanceDtos = balanceService.getBalance(balanceProvider);

        log.debug("Анализ данных и построение прогнозов");
        PredictionDto prediction = predictionService.createPrediction(balanceDtos);

        log.debug("Отправка уведомлений (сервис уведомлений) о необходимости пополнить баланс");
        switch (prediction.getStatus()) {
            case UP_BALANCE -> {
                log.debug("По результатам расчета необходимо пополнить баланс");
                notificationService.sendNotification(prediction);
            }
            case NOTHING -> log.debug("По результатам расчета баланс пополнять не требуется");
        }

        log.debug("Окончание работы метода balancePrediction() сервиса BalancePredictionService");
    }
}
