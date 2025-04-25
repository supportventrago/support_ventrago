package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.client.BalanceServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.model.balance.BalanceDataResponseModel;
import ru.egartech.balancepredictionservice.model.balance.BalanceProvider;
import ru.egartech.balancepredictionservice.service.BalanceService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    @Value("${application.external-service.balance-service.count-months-for-selection}")
    private int countMonths;
    @Value("${application.external-service.balance-service.step-for-selection}")
    private int step;
    @Value("${application.external-service.balance-service.pagination.start-page-index}")
    private int startPageIndex;
    @Value("${application.external-service.balance-service.pagination.size-page}")
    private int sizePage;

    private final BalanceServiceClient balanceServiceClient;
    private final BalanceMapper balanceMapper;

    @Override
    public List<BalanceDto> getBalance(BalanceProvider balanceProvider) {
        log.debug("Начало работы метода getMetrics() сервиса MetricsServiceImpl");
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusMonths(countMonths);
        BalanceDataResponseModel balanceDataResponseModel =
                balanceServiceClient.getBalanceRange(balanceProvider, start, end, step, startPageIndex, sizePage);
        List<BalanceDto> balanceDtos =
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
        log.debug("Окончание работы метода getMetrics() сервиса MetricsServiceImpl");
        return balanceDtos;
    }
}
