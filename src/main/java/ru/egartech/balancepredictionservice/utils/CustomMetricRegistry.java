package ru.egartech.balancepredictionservice.utils;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.egartech.balancepredictionservice.dto.enumeration.SchedulerType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class CustomMetricRegistry {

    public static final String SUCCESSFUL = "successful";
    public static final String UNSUCCESSFUL = "unsuccessful";
    public static final String START_TIME = "startTime";
    public static final String STATUS = "status";
    public static final String INTERVAL = "interval";

    public static final String REPLENISHMENT_OPERATION = "replenishmentOperation";
    public static final String SUM_REPLENISHMENT_OPERATION = "sumReplenishmentOperation";
    public static final String BALANCE_PREDICTION_ALFA = "balancePrediction";
    public static final String PRODUCTION_CALENDAR = "productionCalendar";
    public static final String PERIODICAL_TRANSACTION_ALFA = "periodicalTransactionAlfa";
    public static final String TRANSFER_STATUS_ALFA = "transferStatusAlfa";

    private final AtomicInteger successfulReplenishmentOperation = new AtomicInteger(0);
    private final AtomicInteger unsuccessfulReplenishmentOperation = new AtomicInteger(0);
    private final AtomicReference<BigDecimal> successfulSumReplenishmentOperation = new AtomicReference<>(BigDecimal.ZERO);

    private final AtomicLong startTimePredictionBalanceAlfaScheduler = new AtomicLong(0);
    private final AtomicLong startTimeFillProductionCalendarScheduler = new AtomicLong(0);
    private final AtomicLong startTimeFillHistoryTransactionAlfaScheduler = new AtomicLong(0);
    private final AtomicLong startTimeFillTransferStatusAlfaScheduler = new AtomicLong(0);

    private final AtomicInteger statusPredictionBalanceAlfaScheduler = new AtomicInteger(0);
    private final AtomicInteger statusFillProductionCalendarScheduler = new AtomicInteger(0);
    private final AtomicInteger statusFillHistoryTransactionAlfaScheduler = new AtomicInteger(0);
    private final AtomicInteger statusFillTransferStatusAlfaScheduler = new AtomicInteger(0);

    private final AtomicLong intervalPredictionBalanceAlfaScheduler = new AtomicLong(0);
    private final AtomicLong intervalFillProductionCalendarScheduler = new AtomicLong(0);
    private final AtomicLong intervalFillHistoryTransactionAlfaScheduler = new AtomicLong(0);
    private final AtomicLong intervalFillTransferStatusAlfaScheduler = new AtomicLong(0);

    public CustomMetricRegistry(@Autowired final MeterRegistry meterRegistry) {
        Gauge.builder("replenishment_operation.successful.count", successfulReplenishmentOperation, AtomicInteger::get)
                .tag(SUCCESSFUL, REPLENISHMENT_OPERATION)
                .description("Количество успешных переводов выполненных через сервис интеграции с альфа банком")
                .register(meterRegistry);
        Gauge.builder("replenishment_operation.unsuccessful.count", unsuccessfulReplenishmentOperation, AtomicInteger::get)
                .tag(UNSUCCESSFUL, REPLENISHMENT_OPERATION)
                .description("Количество не успешных переводов выполненных через сервис интеграции с альфа банком")
                .register(meterRegistry);
        Gauge.builder("replenishment_operation.successful.sum", successfulSumReplenishmentOperation, summ -> summ.get().doubleValue())
                .tag(SUCCESSFUL, SUM_REPLENISHMENT_OPERATION)
                .description("Сумма денежных средств успешных переводов выполненных через сервис интеграции с альфа банком")
                .register(meterRegistry);

        Gauge.builder("startTimeBalancePredictionScheduler", startTimePredictionBalanceAlfaScheduler, AtomicLong::get)
                .tag(START_TIME, BALANCE_PREDICTION_ALFA)
                .description("Время последнего запуска шедулера прогнозирования баланса счета Альфа банка")
                .register(meterRegistry);
        Gauge.builder("startTimeFillProductionCalendarScheduler", startTimeFillProductionCalendarScheduler, AtomicLong::get)
                .tag(START_TIME, PRODUCTION_CALENDAR)
                .description("Время последнего запуска шедулера заполнения производственного календаря")
                .register(meterRegistry);
        Gauge.builder("startTimePeriodicalTransactionAlfaScheduler", startTimeFillHistoryTransactionAlfaScheduler, AtomicLong::get)
                .tag(START_TIME, PERIODICAL_TRANSACTION_ALFA)
                .description("Время последнего запуска шедулера получения последних транзакций отработанных по счету в Альфа-Банке")
                .register(meterRegistry);
        Gauge.builder("startTimeTransferStatusAlfaScheduler", startTimeFillTransferStatusAlfaScheduler, AtomicLong::get)
                .tag(START_TIME, TRANSFER_STATUS_ALFA)
                .description("Время последнего запуска шедулера проверки статуса проведения платежей в Альфа банке")
                .register(meterRegistry);

        Gauge.builder("statusPredictionBalanceAlfaScheduler", statusPredictionBalanceAlfaScheduler, AtomicInteger::get)
                .tag(STATUS, TRANSFER_STATUS_ALFA)
                .description("Статус шедулера прогнозирования баланса счета Альфа банка (1 - отработал корректно, 0 - отработал с ошибкой)")
                .register(meterRegistry);
        Gauge.builder("statusFillProductionCalendarScheduler", statusFillProductionCalendarScheduler, AtomicInteger::get)
                .tag(STATUS, TRANSFER_STATUS_ALFA)
                .description("Статус шедулера заполнения производственного календаря (1 - отработал корректно, 0 - отработал с ошибкой)")
                .register(meterRegistry);
        Gauge.builder("statusFillHistoryTransactionAlfaScheduler", statusFillHistoryTransactionAlfaScheduler, AtomicInteger::get)
                .tag(STATUS, TRANSFER_STATUS_ALFA)
                .description("Статус шедулера получения последних транзакций отработанных по счету в Альфа-Банке (1 - отработал корректно, 0 - отработал с ошибкой)")
                .register(meterRegistry);
        Gauge.builder("statusFillTransferStatusAlfaScheduler", statusFillTransferStatusAlfaScheduler, AtomicInteger::get)
                .tag(STATUS, TRANSFER_STATUS_ALFA)
                .description("Статус шедулера проверки статуса проведения платежей в Альфа банке (1 - отработал корректно, 0 - отработал с ошибкой)")
                .register(meterRegistry);

        Gauge.builder("intervalPredictionBalanceAlfaScheduler", intervalPredictionBalanceAlfaScheduler, AtomicLong::get)
                .tag(INTERVAL, TRANSFER_STATUS_ALFA)
                .description("Интервал шедулера прогнозирования баланса счета Альфа банка (в секундах)")
                .register(meterRegistry);
        Gauge.builder("intervalFillProductionCalendarScheduler", intervalFillProductionCalendarScheduler, AtomicLong::get)
                .tag(INTERVAL, TRANSFER_STATUS_ALFA)
                .description("Интервал шедулера заполнения производственного календаря (в секундах)")
                .register(meterRegistry);
        Gauge.builder("intervalFillHistoryTransactionAlfaScheduler", intervalFillHistoryTransactionAlfaScheduler, AtomicLong::get)
                .tag(INTERVAL, TRANSFER_STATUS_ALFA)
                .description("Интервал шедулера получения последних транзакций отработанных по счету в Альфа-Банке (в секундах)")
                .register(meterRegistry);
        Gauge.builder("intervalFillTransferStatusAlfaScheduler", intervalFillTransferStatusAlfaScheduler, AtomicLong::get)
                .tag(INTERVAL, TRANSFER_STATUS_ALFA)
                .description("Интервал шедулера проверки статуса проведения платежей в Альфа банке (в секундах)")
                .register(meterRegistry);
    }

    public void incrementSuccessfulReplenishmentOperation() {
        successfulReplenishmentOperation.incrementAndGet();
    }

    public void incrementUnsuccessfulReplenishmentOperation() {
        unsuccessfulReplenishmentOperation.incrementAndGet();
    }

    public void setSuccessfulSumReplenishmentOperation(long replenishmentValue) {
        BigDecimal summ = successfulSumReplenishmentOperation.get()
                .add(BigDecimal.valueOf(replenishmentValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        successfulSumReplenishmentOperation.set(summ);
    }

    public void setStartTimeScheduler(SchedulerType schedulerType) {
        switch (schedulerType) {
            case PREDICTION_BALANCE_ALFA -> startTimePredictionBalanceAlfaScheduler.set(getUnixTime());
            case FILL_PRODUCTION_CALENDAR -> startTimeFillProductionCalendarScheduler.set(getUnixTime());
            case FILL_HISTORY_TRANSACTION_ALFA -> startTimeFillHistoryTransactionAlfaScheduler.set(getUnixTime());
            case FILL_TRANSFER_STATUS_ALFA -> startTimeFillTransferStatusAlfaScheduler.set(getUnixTime());
            case null, default -> throw new RuntimeException("Передан некорректный енам SchedulerType");
        }
    }

    public void setStatusScheduler(SchedulerType schedulerType, boolean isSuccessfully) {
        int value = isSuccessfully ? 1 : 0;
        switch (schedulerType) {
            case PREDICTION_BALANCE_ALFA -> statusPredictionBalanceAlfaScheduler.set(value);
            case FILL_PRODUCTION_CALENDAR -> statusFillProductionCalendarScheduler.set(value);
            case FILL_HISTORY_TRANSACTION_ALFA -> statusFillHistoryTransactionAlfaScheduler.set(value);
            case FILL_TRANSFER_STATUS_ALFA -> statusFillTransferStatusAlfaScheduler.set(value);
            case null, default -> throw new RuntimeException("Передан некорректный енам SchedulerType");
        }
    }

    public void setIntervalScheduler(SchedulerType schedulerType, long intervalInSeconds) {
        switch (schedulerType) {
            case PREDICTION_BALANCE_ALFA -> intervalPredictionBalanceAlfaScheduler.set(intervalInSeconds);
            case FILL_PRODUCTION_CALENDAR -> intervalFillProductionCalendarScheduler.set(intervalInSeconds);
            case FILL_HISTORY_TRANSACTION_ALFA -> intervalFillHistoryTransactionAlfaScheduler.set(intervalInSeconds);
            case FILL_TRANSFER_STATUS_ALFA -> intervalFillTransferStatusAlfaScheduler.set(intervalInSeconds);
            case null, default -> throw new RuntimeException("Передан некорректный енам SchedulerType");
        }
    }

    private long getUnixTime() {
        LocalDateTime localTime = LocalDateTime.now();
        ZoneId zoneId = ZoneId.systemDefault();
        return localTime.atZone(zoneId).toEpochSecond();
    }

}
