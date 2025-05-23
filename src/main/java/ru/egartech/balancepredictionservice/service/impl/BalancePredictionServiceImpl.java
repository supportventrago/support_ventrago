package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;
import ru.egartech.balancepredictionservice.service.BalanceService;
import ru.egartech.balancepredictionservice.service.NotificationService;
import ru.egartech.balancepredictionservice.service.PredictionService;
import ru.egartech.balancepredictionservice.service.ProductionCalendarService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalancePredictionServiceImpl implements BalancePredictionService {

    @Value("${application.external-service.balance-service.step-for-selection}")
    private int step;

    private final BalanceService balanceService;
    private final ProductionCalendarService productionCalendarService;
    private final PredictionService predictionService;
    private final NotificationService notificationService;

    @Override
    public void balancePrediction(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода balancePrediction() сервиса BalancePredictionService для счета в {}", balanceProvider);

        log.info("Получение баланса из BalanceService");
        List<BalanceMetricDto> balanceMetricDtoList = balanceService.getBalanceMetricsFromExternalService(balanceProvider);
        log.info("Получены метрики баланса в количестве: {}", balanceMetricDtoList.size());

        log.info("Обогащение баланса коэффициентами риска из производственного календаря");
        LocalDateTime firstTimeMetricBalance = balanceMetricDtoList.stream()
                .min(Comparator.comparing(BalanceMetricDto::getTime))
                .orElseThrow(() -> new BusinessException("Не найдена минимальная дата в метриках баланса"))
                .getTime();
        LocalDateTime lastTimeMetricBalance = balanceMetricDtoList.stream()
                .max(Comparator.comparing(BalanceMetricDto::getTime))
                .orElseThrow(() -> new BusinessException("Не найдена максимальная дата в метриках баланса"))
                .getTime();
        LocalDate from = firstTimeMetricBalance.toLocalDate();
        LocalDate to = lastTimeMetricBalance.toLocalDate();
        List<ProductionCalendarDto> productionCalendarDtoList = productionCalendarService.getCalendarBetweenDate(from, to);
        balanceMetricDtoList.forEach(balanceMetricDto -> productionCalendarDtoList.stream()
                .filter(productionCalendarDto ->
                        productionCalendarDto.getDate().equals(balanceMetricDto.getTime().toLocalDate()))
                .forEach(productionCalendarDto ->
                        balanceMetricDto.setRiskCoefficient(productionCalendarDto.getRiskCoefficient())));

        log.info("Получение временной отметки начала прогнозного периода");
        LocalDateTime startPredictionInterval = lastTimeMetricBalance.plusSeconds(step);
        log.info("Начала прогнозного периода: {}", startPredictionInterval);

        log.info("Анализ производственного календаря для получения периода прогнозирования");
        List<ProductionCalendarDto> predictionProductionCalendarDtoList =
                productionCalendarService.getCalendarBetweenStartAndNextWorkday(startPredictionInterval.toLocalDate());
        if (predictionProductionCalendarDtoList.isEmpty()) {
            throw new BusinessException("Не найдено периода прогнозирования до следующего рабочего дня");
        }
        log.info("Период прогнозирования {} - {}", predictionProductionCalendarDtoList.getFirst().getDate(),
                predictionProductionCalendarDtoList.getLast().getDate());

        log.info("Анализ данных и построение прогнозов");
        BalanceDto balance = predictionService
                .createPrediction(balanceMetricDtoList, predictionProductionCalendarDtoList, startPredictionInterval);
        balance.setBalanceProvider(balanceProvider);
        log.info("Получен прогноз: {}", balance);

        log.info("Отправка уведомлений (сервис уведомлений) о необходимости пополнить баланс");
        switch (balance.getPredictionStatus()) {
            case UP_BALANCE -> {
                if (balanceService.isBalanceReplenishedOrIsNewBalance(balanceProvider, balanceMetricDtoList)) {
                    log.info("По результатам расчета необходимо пополнить баланс");
                    notificationService.sendNotification(balance);
                    balanceService.saveBalance(balance);
                    log.info("Уведомление о необходимости пополнить баланс отправлено, прогноз сохранен в БД");
                }
            }
            case NOTHING -> log.info("По результатам расчета баланс пополнять не требуется");
        }

        log.debug("Окончание работы метода balancePrediction() сервиса BalancePredictionService для счета в {}", balanceProvider);
    }
}
