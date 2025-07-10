package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.egartech.balancepredictionservice.client.BalanceServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.PredictDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;
import ru.egartech.balancepredictionservice.entity.BalanceEntity;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.model.balance.BalanceDataResponseModel;
import ru.egartech.balancepredictionservice.model.balance.CurrentBalanceModel;
import ru.egartech.balancepredictionservice.model.balance.WriteOffDataResponseModel;
import ru.egartech.balancepredictionservice.repository.BalanceRepository;
import ru.egartech.balancepredictionservice.service.BalanceService;
import ru.egartech.balancepredictionservice.utils.NumberPredictor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    @Value("${application.external-service.balance-service.count-days-for-selection}")
    private int countDays;
    @Value("${application.external-service.balance-service.step-for-selection}")
    private int step;
    @Value("${application.external-service.balance-service.pagination.start-page-index}")
    private int startPageIndex;
    @Value("${application.external-service.balance-service.pagination.size-page}")
    private int sizePage;
    @Value("${application.business-logic.prediction-balance.thresh-hold}")
    private long threshHold;

    private final BalanceServiceClient balanceServiceClient;
    private final BalanceMapper balanceMapper;
    private final BalanceRepository balanceRepository;

    @Override
    public List<BalanceMetricDto> getBalanceMetricsFromExternalService(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода getBalanceMetricsFromExternalService() сервиса MetricsServiceImpl");
        LocalDate end = LocalDateTime.now().minusSeconds(step).toLocalDate();
        LocalDate start = end.minusDays(countDays);
        BalanceDataResponseModel balanceDataResponseModel =
                balanceServiceClient.getBalanceRange(balanceProvider, start, end, step, startPageIndex, sizePage);
        List<BalanceMetricDto> balanceDtos =
                new ArrayList<>(balanceMapper.mapModelListToDtoList(balanceDataResponseModel.getBalanceList()));
        int totalPages = balanceDataResponseModel.getPagination().getTotalPages();
        if (totalPages > 1) {
            for (int i = 2; i <= totalPages; i++) {
                int currentSizePage = balanceDataResponseModel.getPagination().getSizePage();
                BalanceDataResponseModel secondBalanceDataResponseModel =
                        balanceServiceClient.getBalanceRange(balanceProvider, start, end, step, i, currentSizePage);
                balanceDtos.addAll(balanceMapper.mapModelListToDtoList(secondBalanceDataResponseModel.getBalanceList()));
            }
        }
        log.debug("Окончание работы метода getBalanceMetricsFromExternalService() сервиса MetricsServiceImpl");
        return balanceDtos;
    }

    @Override
    public List<BalanceMetricDto> getWriteOffMetricsFromExternalService(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода getWriteOffMetricsFromExternalService() сервиса MetricsServiceImpl");
        LocalDate end = LocalDateTime.now().minusSeconds(step).toLocalDate();
        LocalDate start = end.minusDays(countDays);
        WriteOffDataResponseModel writeOffDataResponseModel =
                balanceServiceClient.getWriteOffRange(balanceProvider, start, end, step, startPageIndex, sizePage);
        List<BalanceMetricDto> writeOffDtos =
                new ArrayList<>(balanceMapper.mapModelListToDtoList(writeOffDataResponseModel.getMetricList()));
        int totalPages = writeOffDataResponseModel.getPagination().getTotalPages();
        if (totalPages > 1) {
            for (int i = 2; i <= totalPages; i++) {
                int currentSizePage = writeOffDataResponseModel.getPagination().getSizePage();
                WriteOffDataResponseModel secondWriteOffDataResponseModel =
                        balanceServiceClient.getWriteOffRange(balanceProvider, start, end, step, i, currentSizePage);
                writeOffDtos.addAll(balanceMapper.mapModelListToDtoList(secondWriteOffDataResponseModel.getMetricList()));
            }
        }
        log.debug("Окончание работы метода getWriteOffMetricsFromExternalService() сервиса MetricsServiceImpl");
        return writeOffDtos;
    }

    @Override
    public Long getCurrentBalanceFromExternalService(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода getCurrentBalanceFromExternalService() сервиса MetricsServiceImpl");
        CurrentBalanceModel currentBalance = balanceServiceClient.getCurrentBalance(balanceProvider);
        log.debug("Окончание работы метода getCurrentBalanceFromExternalService() сервиса MetricsServiceImpl");
        return currentBalance.getCurrentBalance();
    }

    @Override
    @Transactional(readOnly = true)
    public BalanceDto getLastBalance(BalanceProvider balanceProvider) {
        log.debug("Начало получения последнего баланса из БД, счет: {}", balanceProvider);
        BalanceEntity balanceEntity = balanceRepository.findFirstByBalanceProviderOrderByTimestampDesc(balanceProvider)
                .orElseThrow(() -> new BusinessException("Не найден последний прогнозируемый баланс для счета: " + balanceProvider));
        BalanceDto balanceDto = balanceMapper.mapEntityToDto(balanceEntity);
        log.debug("Окончание получения последнего баланса из БД, баланс: {}", balanceDto);
        return balanceDto;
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
    @Transactional(readOnly = true)
    public boolean isBalanceReplenishedOrIsNewBalance(BalanceProvider balanceProvider, List<BalanceMetricDto> balanceMetrics) {
        log.debug("Начало метода определения пополнения баланса счета в {}", balanceProvider);
        Optional<BalanceEntity> optionalBalanceEntity = balanceRepository.findFirstByBalanceProviderOrderByTimestampDesc(balanceProvider);
        if (optionalBalanceEntity.isEmpty()) {
            log.info("Записей пополнения баланса на счет {} не найдено. Счет можно пополнить.", balanceProvider);
            return true;
        }
        BalanceDto lastBalance = balanceMapper.mapEntityToDto(optionalBalanceEntity.get());
        Map<LocalDateTime, Long> mapBalanceMetrics =
                balanceMetrics.stream().collect(Collectors.toMap(BalanceMetricDto::getTime, BalanceMetricDto::getValue));
        List<LocalDateTime> keys = mapBalanceMetrics.keySet().stream()
                .sorted(Comparator.reverseOrder())
                .filter(key -> key.isAfter(lastBalance.getTimestamp())).toList();
        List<Long> values = keys.stream()
                .map(mapBalanceMetrics::get)
                .toList();
        boolean result = IntStream.range(0, values.size() - 1)
                .mapToObj(i -> values.get(i) > values.get(i + 1))
                .anyMatch(value -> value);
        log.info("Баланс счета {} {} после последнего уведомления от {}",
                balanceProvider, result ? "ПОПОЛНЯЛСЯ" : "НЕ ПОПОЛНЯЛСЯ", lastBalance.getTimestamp());
        log.debug("Окончание метода определения пополнения баланса счета в {}", balanceProvider);
        return result;
    }

    @Override
    public void calculateMetricsWithoutUpBalance(List<BalanceMetricDto> balanceMetrics) {
        // определение тренда на повышение баланса
        List<BalanceMetricDto> upBalanceMetrics = IntStream.range(0, balanceMetrics.size() - 1)
                .filter(i -> balanceMetrics.get(i).getValue() < balanceMetrics.get(i + 1).getValue())
                .mapToObj(i -> balanceMetrics.get(i + 1))
                .toList();

        AtomicLong upBalance = new AtomicLong(0);
        IntStream.range(0, balanceMetrics.size())
                .forEach(i -> {
                    boolean b = upBalanceMetrics.stream()
                            .anyMatch(balanceMetricDto -> balanceMetricDto.getTime().equals(balanceMetrics.get(i).getTime()));
                    if (b) {
                        List<Long> valuesForPredictDownBalance;
                        Long resultPredictDownBalance;
                        if (i > 3) {
                            valuesForPredictDownBalance = List.of(balanceMetrics.get(i - 4).getValue(),
                                    balanceMetrics.get(i - 3).getValue(),
                                    balanceMetrics.get(i - 2).getValue(),
                                    balanceMetrics.get(i - 1).getValue());
                            resultPredictDownBalance = NumberPredictor
                                    .predictNumbers(valuesForPredictDownBalance, 1, NumberPredictor.PredictionDirection.FORWARD)
                                    .getFirst();
                        } else {
                            valuesForPredictDownBalance = List.of(balanceMetrics.get(i + 1).getValue(),
                                    balanceMetrics.get(i + 2).getValue(),
                                    balanceMetrics.get(i + 3).getValue(),
                                    balanceMetrics.get(i + 4).getValue());
                            resultPredictDownBalance = NumberPredictor
                                    .predictNumbers(valuesForPredictDownBalance, 1, NumberPredictor.PredictionDirection.BACKWARD)
                                    .getFirst();
                        }
                        upBalance.set(balanceMetrics.get(i).getValue() - resultPredictDownBalance);
                    }
                    balanceMetrics.get(i).setValue(balanceMetrics.get(i).getValue() - upBalance.get());
                });
    }

    @Override
    public BalanceDto calculateBalance(BalanceProvider balanceProvider, long currentBalance, PredictDto predict) {
        BalanceDto balance = new BalanceDto();
        balance.setBalanceProvider(balanceProvider);
        balance.setPrecisionPercentage(80);
        long sumDownBalance = predict.getLastMetricValue() - predict.getLastPredictionValue();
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
        log.info("Баланс = {}", balance);
        return balance;
    }
}
