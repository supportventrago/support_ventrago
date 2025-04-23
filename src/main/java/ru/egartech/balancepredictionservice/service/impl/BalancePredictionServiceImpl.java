package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.dto.WorkingTimeIntervalDto;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.service.*;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalancePredictionServiceImpl implements BalancePredictionService {

    private final BalanceService balanceService;
    private final CalendarService calendarService;
    private final FileService fileService;
    private final PredictionService predictionService;
    private final NotificationService notificationService;


    @Override
    public void balancePrediction() {
        log.debug("Начало работы метода balancePrediction() сервиса BalancePredictionService");

        log.debug("Получение баланса из BalanceService");
        List<BalanceDto> balanceDtos = balanceService.getBalance();

        log.debug("Получение рабочего времени организации");
        List<WorkingTimeIntervalDto> calendar = calendarService.getCalendar();

        log.debug("Анализ данных и построение прогнозов");
        fileService.writeToCsvFile(balanceDtos);
        PredictionDto prediction = predictionService.createPrediction();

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
