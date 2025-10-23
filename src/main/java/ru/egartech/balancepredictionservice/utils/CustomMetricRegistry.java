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

    private static final String CODE_FUNCTION = "code_function";
    private static final String REPEATABILITY = "repeatability";

    private static final String REPLENISHMENT_OPERATION = "replenishmentOperation";
    private static final String CHECK_BALANCE_ALFA_JOB = "checkBalanceAlfaJob";
    private static final String FILL_PRODUCTION_CALENDAR_JOB = "fillProductionCalendarJob";
    private static final String FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB = "fillProductionCalendarFromCurrentYearJob";
    private static final String GET_PERIODICAL_TRANSACTION_ALFA_JOB = "getPeriodicalTransactionAlfaJob";
    private static final String FILL_OLD_TRANSACTION_ALFA_JOB = "fillOldTransactionAlfaJob";
    private static final String CHECK_TRANSFER_STATUS_ALFA_JOB = "checkTransferStatusAlfaJob";
    private static final String START_SERVICE_JOB = "startServiceJob";
    private static final String REGULAR = "regular";
    private static final String SINGLE = "single";

    private final AtomicInteger successfulReplenishmentOperation = new AtomicInteger(0);
    private final AtomicInteger unsuccessfulReplenishmentOperation = new AtomicInteger(0);
    private final AtomicReference<BigDecimal> successfulSumReplenishmentOperation = new AtomicReference<>(BigDecimal.ZERO);

    private final AtomicLong startTimeCheckBalanceAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong startTimeFillProductionCalendarJobMetric = new AtomicLong(0);
    private final AtomicLong startTimeFillProductionCalendarFromCurrentYearJobMetric = new AtomicLong(0);
    private final AtomicLong startTimeGetPeriodicalTransactionAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong startTimeFillOldTransactionAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong startTimeCheckTransferStatusAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong startTimeStartServiceJobMetric = new AtomicLong(0);

    private final AtomicLong endTimeCheckBalanceAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong endTimeFillProductionCalendarJobMetric = new AtomicLong(0);
    private final AtomicLong endTimeFillProductionCalendarFromCurrentYearJobMetric = new AtomicLong(0);
    private final AtomicLong endTimeGetPeriodicalTransactionAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong endTimeFillOldTransactionAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong endTimeCheckTransferStatusAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong endTimeStartServiceJobMetric = new AtomicLong(0);

    private final AtomicLong intervalCheckBalanceAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong intervalFillProductionCalendarJobMetric = new AtomicLong(0);
    private final AtomicLong intervalFillProductionCalendarFromCurrentYearJobMetric = new AtomicLong(0);
    private final AtomicLong intervalGetPeriodicalTransactionAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong intervalFillOldTransactionAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong intervalCheckTransferStatusAlfaJobMetric = new AtomicLong(0);
    private final AtomicLong intervalStartServiceJobMetric = new AtomicLong(0);

    private final AtomicInteger statusCheckBalanceAlfaJobMetric = new AtomicInteger(0);
    private final AtomicInteger statusFillProductionCalendarJobMetric = new AtomicInteger(0);
    private final AtomicInteger statusFillProductionCalendarFromCurrentYearJobMetric = new AtomicInteger(0);
    private final AtomicInteger statusGetPeriodicalTransactionAlfaJobMetric = new AtomicInteger(0);
    private final AtomicInteger statusFillOldTransactionAlfaJobMetric = new AtomicInteger(0);
    private final AtomicInteger statusCheckTransferStatusAlfaJobMetric = new AtomicInteger(0);
    private final AtomicInteger statusStartServiceJobMetric = new AtomicInteger(0);

    private static final String schedulerStartTimeTimestampSecondsGaugeName = "scheduler_start_time_timestamp_seconds";
    private static final String schedulerEndTimeTimestampSecondsGaugeName = "scheduler_end_time_timestamp_seconds";
    private static final String schedulerIntervalSecondsGaugeName = "scheduler_interval_seconds";
    private static final String schedulerStatusGaugeName = "scheduler_status";

    private static final String schedulerStartTimeTimestampSecondsGaugeDescription = "Время последнего запуска шедулера (Unix Timestamp)";
    private static final String schedulerEndTimeTimestampSecondsGaugeDescription = "Время последнего окончания работы шедулера (Unix Timestamp)";
    private static final String schedulerIntervalSecondsGaugeDescription = "Интервал шедулера (в секундах)";
    private static final String schedulerStatusGaugeDescription = "Статус шедулера (1 - отработал корректно, 0 - отработал с ошибкой)";

    public CustomMetricRegistry(@Autowired final MeterRegistry meterRegistry) {
        Gauge.builder("replenishment_operation.successful.count", successfulReplenishmentOperation, AtomicInteger::get)
                .tag(CODE_FUNCTION, REPLENISHMENT_OPERATION)
                .description("Количество успешных переводов выполненных через сервис интеграции с альфа банком")
                .register(meterRegistry);
        Gauge.builder("replenishment_operation.unsuccessful.count", unsuccessfulReplenishmentOperation, AtomicInteger::get)
                .tag(CODE_FUNCTION, REPLENISHMENT_OPERATION)
                .description("Количество не успешных переводов выполненных через сервис интеграции с альфа банком")
                .register(meterRegistry);
        Gauge.builder("replenishment_operation.successful.sum", successfulSumReplenishmentOperation, summ -> summ.get().doubleValue())
                .tag(CODE_FUNCTION, REPLENISHMENT_OPERATION)
                .description("Сумма денежных средств успешных переводов выполненных через сервис интеграции с альфа банком")
                .register(meterRegistry);

        Gauge.builder(schedulerStartTimeTimestampSecondsGaugeName, startTimeCheckBalanceAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, CHECK_BALANCE_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerStartTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStartTimeTimestampSecondsGaugeName, startTimeFillProductionCalendarJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_PRODUCTION_CALENDAR_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerStartTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStartTimeTimestampSecondsGaugeName, startTimeFillProductionCalendarFromCurrentYearJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerStartTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStartTimeTimestampSecondsGaugeName, startTimeGetPeriodicalTransactionAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, GET_PERIODICAL_TRANSACTION_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerStartTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStartTimeTimestampSecondsGaugeName, startTimeFillOldTransactionAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_OLD_TRANSACTION_ALFA_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerStartTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStartTimeTimestampSecondsGaugeName, startTimeCheckTransferStatusAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, CHECK_TRANSFER_STATUS_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerStartTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStartTimeTimestampSecondsGaugeName, startTimeStartServiceJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, START_SERVICE_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerStartTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);

        Gauge.builder(schedulerEndTimeTimestampSecondsGaugeName, endTimeCheckBalanceAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, CHECK_BALANCE_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerEndTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerEndTimeTimestampSecondsGaugeName, endTimeFillProductionCalendarJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_PRODUCTION_CALENDAR_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerEndTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerEndTimeTimestampSecondsGaugeName, endTimeFillProductionCalendarFromCurrentYearJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerEndTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerEndTimeTimestampSecondsGaugeName, endTimeGetPeriodicalTransactionAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, GET_PERIODICAL_TRANSACTION_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerEndTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerEndTimeTimestampSecondsGaugeName, endTimeFillOldTransactionAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_OLD_TRANSACTION_ALFA_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerEndTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerEndTimeTimestampSecondsGaugeName, endTimeCheckTransferStatusAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, CHECK_TRANSFER_STATUS_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerEndTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerEndTimeTimestampSecondsGaugeName, endTimeStartServiceJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, START_SERVICE_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerEndTimeTimestampSecondsGaugeDescription)
                .register(meterRegistry);

        Gauge.builder(schedulerIntervalSecondsGaugeName, intervalCheckBalanceAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, CHECK_BALANCE_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerIntervalSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerIntervalSecondsGaugeName, intervalFillProductionCalendarJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_PRODUCTION_CALENDAR_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerIntervalSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerIntervalSecondsGaugeName, intervalFillProductionCalendarFromCurrentYearJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerIntervalSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerIntervalSecondsGaugeName, intervalGetPeriodicalTransactionAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, GET_PERIODICAL_TRANSACTION_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerIntervalSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerIntervalSecondsGaugeName, intervalFillOldTransactionAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, FILL_OLD_TRANSACTION_ALFA_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerIntervalSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerIntervalSecondsGaugeName, intervalCheckTransferStatusAlfaJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, CHECK_TRANSFER_STATUS_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerIntervalSecondsGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerIntervalSecondsGaugeName, intervalStartServiceJobMetric, AtomicLong::get)
                .tag(CODE_FUNCTION, START_SERVICE_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerIntervalSecondsGaugeDescription)
                .register(meterRegistry);

        Gauge.builder(schedulerStatusGaugeName, statusCheckBalanceAlfaJobMetric, AtomicInteger::get)
                .tag(CODE_FUNCTION, CHECK_BALANCE_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerStatusGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStatusGaugeName, statusFillProductionCalendarJobMetric, AtomicInteger::get)
                .tag(CODE_FUNCTION, FILL_PRODUCTION_CALENDAR_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerStatusGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStatusGaugeName, statusFillProductionCalendarFromCurrentYearJobMetric, AtomicInteger::get)
                .tag(CODE_FUNCTION, FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerStatusGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStatusGaugeName, statusGetPeriodicalTransactionAlfaJobMetric, AtomicInteger::get)
                .tag(CODE_FUNCTION, GET_PERIODICAL_TRANSACTION_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerStatusGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStatusGaugeName, statusFillOldTransactionAlfaJobMetric, AtomicInteger::get)
                .tag(CODE_FUNCTION, FILL_OLD_TRANSACTION_ALFA_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerStatusGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStatusGaugeName, statusCheckTransferStatusAlfaJobMetric, AtomicInteger::get)
                .tag(CODE_FUNCTION, CHECK_TRANSFER_STATUS_ALFA_JOB)
                .tag(REPEATABILITY, REGULAR)
                .description(schedulerStatusGaugeDescription)
                .register(meterRegistry);
        Gauge.builder(schedulerStatusGaugeName, statusStartServiceJobMetric, AtomicInteger::get)
                .tag(CODE_FUNCTION, START_SERVICE_JOB)
                .tag(REPEATABILITY, SINGLE)
                .description(schedulerStatusGaugeDescription)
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
            case CHECK_BALANCE_ALFA_JOB -> startTimeCheckBalanceAlfaJobMetric.set(getUnixTime());
            case FILL_PRODUCTION_CALENDAR_JOB -> startTimeFillProductionCalendarJobMetric.set(getUnixTime());
            case FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB -> startTimeFillProductionCalendarFromCurrentYearJobMetric.set(getUnixTime());
            case GET_PERIODICAL_TRANSACTION_ALFA_JOB -> startTimeGetPeriodicalTransactionAlfaJobMetric.set(getUnixTime());
            case FILL_OLD_TRANSACTION_ALFA_JOB -> startTimeFillOldTransactionAlfaJobMetric.set(getUnixTime());
            case CHECK_TRANSFER_STATUS_ALFA_JOB -> startTimeCheckTransferStatusAlfaJobMetric.set(getUnixTime());
            case START_SERVICE_JOB -> startTimeStartServiceJobMetric.set(getUnixTime());
            case null, default -> throw new RuntimeException("Передан некорректный енам SchedulerType");
        }
    }

    public void setEndTimeScheduler(SchedulerType schedulerType) {
        switch (schedulerType) {
            case CHECK_BALANCE_ALFA_JOB -> endTimeCheckBalanceAlfaJobMetric.set(getUnixTime());
            case FILL_PRODUCTION_CALENDAR_JOB -> endTimeFillProductionCalendarJobMetric.set(getUnixTime());
            case FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB -> endTimeFillProductionCalendarFromCurrentYearJobMetric.set(getUnixTime());
            case GET_PERIODICAL_TRANSACTION_ALFA_JOB -> endTimeGetPeriodicalTransactionAlfaJobMetric.set(getUnixTime());
            case FILL_OLD_TRANSACTION_ALFA_JOB -> endTimeFillOldTransactionAlfaJobMetric.set(getUnixTime());
            case CHECK_TRANSFER_STATUS_ALFA_JOB -> endTimeCheckTransferStatusAlfaJobMetric.set(getUnixTime());
            case START_SERVICE_JOB -> endTimeStartServiceJobMetric.set(getUnixTime());
            case null, default -> throw new RuntimeException("Передан некорректный енам SchedulerType");
        }
    }

    public void setIntervalScheduler(SchedulerType schedulerType, long intervalInSeconds) {
        switch (schedulerType) {
            case CHECK_BALANCE_ALFA_JOB -> intervalCheckBalanceAlfaJobMetric.set(intervalInSeconds);
            case FILL_PRODUCTION_CALENDAR_JOB -> intervalFillProductionCalendarJobMetric.set(intervalInSeconds);
            case FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB -> intervalFillProductionCalendarFromCurrentYearJobMetric.set(intervalInSeconds);
            case GET_PERIODICAL_TRANSACTION_ALFA_JOB -> intervalGetPeriodicalTransactionAlfaJobMetric.set(intervalInSeconds);
            case FILL_OLD_TRANSACTION_ALFA_JOB -> intervalFillOldTransactionAlfaJobMetric.set(intervalInSeconds);
            case CHECK_TRANSFER_STATUS_ALFA_JOB -> intervalCheckTransferStatusAlfaJobMetric.set(intervalInSeconds);
            case START_SERVICE_JOB -> intervalStartServiceJobMetric.set(intervalInSeconds);
            case null, default -> throw new RuntimeException("Передан некорректный енам SchedulerType");
        }
    }

    public void setStatusScheduler(SchedulerType schedulerType, boolean isSuccessfully) {
        int value = isSuccessfully ? 1 : 0;
        switch (schedulerType) {
            case CHECK_BALANCE_ALFA_JOB -> statusCheckBalanceAlfaJobMetric.set(value);
            case FILL_PRODUCTION_CALENDAR_JOB -> statusFillProductionCalendarJobMetric.set(value);
            case FILL_PRODUCTION_CALENDAR_FROM_CURRENT_YEAR_JOB -> statusFillProductionCalendarFromCurrentYearJobMetric.set(value);
            case GET_PERIODICAL_TRANSACTION_ALFA_JOB -> statusGetPeriodicalTransactionAlfaJobMetric.set(value);
            case FILL_OLD_TRANSACTION_ALFA_JOB -> statusFillOldTransactionAlfaJobMetric.set(value);
            case CHECK_TRANSFER_STATUS_ALFA_JOB -> statusCheckTransferStatusAlfaJobMetric.set(value);
            case START_SERVICE_JOB -> statusStartServiceJobMetric.set(value);
            case null, default -> throw new RuntimeException("Передан некорректный енам SchedulerType");
        }
    }

    private long getUnixTime() {
        LocalDateTime localTime = LocalDateTime.now();
        ZoneId zoneId = ZoneId.systemDefault();
        return localTime.atZone(zoneId).toEpochSecond();
    }

}
