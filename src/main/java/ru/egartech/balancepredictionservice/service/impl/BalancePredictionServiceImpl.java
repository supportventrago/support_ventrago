package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.IntervalForGetTransactionDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.exception.RestException;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.model.web.BalanceResponseModel;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;
import ru.egartech.balancepredictionservice.service.BalanceService;
import ru.egartech.balancepredictionservice.service.BankIntegrationService;
import ru.egartech.balancepredictionservice.service.NotificationService;
import ru.egartech.balancepredictionservice.service.PredictionService;
import ru.egartech.balancepredictionservice.service.ProductionCalendarService;
import ru.egartech.balancepredictionservice.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalancePredictionServiceImpl implements BalancePredictionService {

    @Value("${application.external-service.balance-service.step-for-selection}")
    private int step;

    private final BalanceService balanceService;
    private final TransactionService transactionService;
    private final ProductionCalendarService productionCalendarService;
    private final PredictionService predictionService;
    private final NotificationService notificationService;
    private final BankIntegrationService bankIntegrationService;
    private final BalanceMapper balanceMapper;

    @Override
    public void balancePredictionWithSendAccountReplenishment(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода balancePredictionWithSendAccountReplenishment() сервиса BalancePredictionServiceImpl");
        log.info("Старт бизнес-процесса прогнозирования баланса для {}", balanceProvider);
        BalanceDto balance = this.balancePrediction(balanceProvider, null, null);
        this.sendReplenishment(balance);
        log.info("Окончание бизнес-процесса прогнозирования баланса для {}", balanceProvider);
        log.debug("Окончание работы метода balancePredictionWithSendAccountReplenishment() сервиса BalancePredictionServiceImpl");
    }

    @Override
    public BalanceResponseModel balancePredictionWeb(BalanceProvider balanceProvider,
                                                     @Nullable LocalDateTime startIntervalForGetTransaction,
                                                     @Nullable LocalDateTime endIntervalForGetTransaction) {
        log.debug("Начало работы метода balancePredictionWeb() сервиса BalancePredictionService для счета в {}", balanceProvider);
        log.info("Принудительный вызов бизнес-процесса прогнозирования баланса для {} из REST ендпойнта", balanceProvider);
        BalanceDto balanceDto = this.balancePrediction(balanceProvider, startIntervalForGetTransaction, endIntervalForGetTransaction);
        this.sendReplenishment(balanceDto);
        BalanceResponseModel response = balanceMapper.mapBalanceDtoToBalanceResponseModel(balanceDto);
        log.info("Окончание принудительного вызова бизнес-процесса прогнозирования баланса для {} из REST ендпойнта", balanceProvider);
        log.debug("Окончание работы метода balancePredictionWeb() сервиса BalancePredictionService для счета в {}", balanceProvider);
        return response;
    }

    @Override
    public String testTransferIntegration(BigDecimal amount, UUID transferId) {
        log.info("Начало работы метода проверки интеграции с Альфа банком");
        String result;
        if (Objects.nonNull(amount) && Objects.isNull(transferId)) {
            log.info("Сумма перевода = {}", amount);
            result = bankIntegrationService.testTransferIntegrationCreateTransfer(amount);
        } else if (Objects.isNull(amount) && Objects.nonNull(transferId)) {
            log.info("Идентификатор трансфера = {}", transferId);
            result = bankIntegrationService.testTransferIntegrationGetStatus(transferId);
        } else {
            throw new RestException("Неверно переданы входные данные", HttpStatus.BAD_REQUEST);
        }
        log.info("Окончание работы метода проверки интеграции с Альфа банком");
        return result;
    }

    public BalanceDto balancePrediction(BalanceProvider balanceProvider,
                                        @Nullable LocalDateTime startIntervalForGetTransaction,
                                        @Nullable LocalDateTime endIntervalForGetTransaction) {
        log.debug("Начало работы метода balancePrediction() сервиса BalancePredictionService для счета в {}", balanceProvider);

        log.info("Корректировка начала и окончания интервала выборки данных по транзакциям списаний из БД (если они не передавались в метод)");
        IntervalForGetTransactionDto intervalForGetTransactionDto = transactionService.correctingIntervalForGetTransaction(
                startIntervalForGetTransaction,
                endIntervalForGetTransaction);
        endIntervalForGetTransaction = intervalForGetTransactionDto.getEndIntervalForGetTransaction();
        startIntervalForGetTransaction = intervalForGetTransactionDto.getStartIntervalForGetTransaction();

        log.info("Получение списаний со счета из BalanceService. balanceProvider={}, startInterval={}, endInterval={}",
                balanceProvider, startIntervalForGetTransaction, endIntervalForGetTransaction);
        List<BalanceMetricDto> balanceMetricDtoList = transactionService.getAggregatedWriteOffMetricList(
                balanceProvider,
                startIntervalForGetTransaction,
                endIntervalForGetTransaction);

        log.info("Получение текущего баланса счета");
        long currentBalance = balanceService.getCurrentBalanceFromExternalService(balanceProvider);

        log.info("Обогащение метрик коэффициентами риска из производственного календаря");
        List<ProductionCalendarDto> productionCalendarDtoList = productionCalendarService.getCalendarBetweenDate(
                startIntervalForGetTransaction.toLocalDate(),
                endIntervalForGetTransaction.toLocalDate());
        balanceMetricDtoList.forEach(balanceMetricDto -> productionCalendarDtoList.stream()
                .filter(productionCalendarDto ->
                        productionCalendarDto.getDate().equals(balanceMetricDto.getTime().toLocalDate()))
                .forEach(productionCalendarDto ->
                        balanceMetricDto.setRiskCoefficient(productionCalendarDto.getRiskCoefficient())));
        log.info("Метрики обогащенные коэффициентами риска List<BalanceMetricDto>={}", balanceMetricDtoList);

        log.info("Получение временной отметки начала прогнозного периода");
        LocalDateTime startPredictionInterval = endIntervalForGetTransaction.plusSeconds(step);
        log.info("Временная отметка начала прогнозного периода: {}", startPredictionInterval);

        log.info("Анализ производственного календаря для получения периода прогнозирования");
        List<ProductionCalendarDto> predictionProductionCalendarDtoList =
                productionCalendarService.getCalendarBetweenStartAndNextWorkday(startPredictionInterval.toLocalDate());
        log.info("Производственный календарь. List<ProductionCalendarDto>={}", predictionProductionCalendarDtoList);
        log.info("Интервал периода прогнозирования определен");

        log.info("Анализ данных и построение прогнозов");
        long predictValue = predictionService
                .createPrediction(balanceMetricDtoList, predictionProductionCalendarDtoList, startPredictionInterval);

        log.info("Вычисление суммы пополнения");
        BalanceDto balance = balanceService.calculateBalance(balanceProvider, currentBalance, predictValue);

        log.debug("Окончание работы метода balancePrediction() сервиса BalancePredictionService для счета в {}", balanceProvider);
        return balance;
    }

    public void sendReplenishment(BalanceDto balance) {
        log.debug("Начало работы метода sendReplenishment() сервиса BalancePredictionService");
        log.info("Отправка пополнения счета через интеграцию с банком");
        switch (balance.getPredictionStatus()) {
            case UP_BALANCE -> {
                log.info("По результатам расчета необходимо пополнить баланс на сумму {}", balance.getBalanceReplenishment());
                bankIntegrationService.createTransfer(balance);
                notificationService.sendNotification(balance);
            }
            case NOTHING -> log.info("По результатам расчета баланс пополнять не требуется");
        }
        log.debug("Окончание работы метода sendReplenishment() сервиса BalancePredictionService");
    }
}
