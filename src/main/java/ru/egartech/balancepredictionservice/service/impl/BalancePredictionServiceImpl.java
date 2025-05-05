package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;
import ru.egartech.balancepredictionservice.service.BalanceService;
import ru.egartech.balancepredictionservice.service.NotificationService;
import ru.egartech.balancepredictionservice.service.PredictionService;
import ru.egartech.balancepredictionservice.service.ProductionCalendarService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalancePredictionServiceImpl implements BalancePredictionService {

    private final BalanceService balanceService;
    private final ProductionCalendarService productionCalendarService;
    private final PredictionService predictionService;
    private final NotificationService notificationService;

    @Override
    public void balancePrediction(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода balancePrediction() сервиса BalancePredictionService для счета в {}", balanceProvider);

        log.debug("Получение баланса из BalanceService");
        List<BalanceMetricDto> balanceMetrics = balanceService.getBalanceMetricsFromExternalService(balanceProvider);

        log.debug("Анализ производственного календаря на предмет количества часов до следующего рабочего дня");
        long countHours = productionCalendarService.getCountHoursToWorkDay();

        log.debug("Анализ данных и построение прогнозов");
        BalanceDto balance = predictionService.createPrediction(balanceMetrics, countHours);
        balance.setBalanceProvider(balanceProvider);

        log.debug("Отправка уведомлений (сервис уведомлений) о необходимости пополнить баланс");
        switch (balance.getPredictionStatus()) {
            case UP_BALANCE -> {
                if (balanceService.isBalanceReplenishedOrIsNewBalance(balanceProvider, balanceMetrics)) {
                    log.debug("По результатам расчета необходимо пополнить баланс");
                    notificationService.sendNotification(balance);
                    balanceService.saveBalance(balance);
                }
            }
            case NOTHING -> log.debug("По результатам расчета баланс пополнять не требуется");
        }

        log.debug("Окончание работы метода balancePrediction() сервиса BalancePredictionService для счета в {}", balanceProvider);
    }
}
