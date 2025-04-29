package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;

import java.util.List;

public interface FileService {

    String writeToCsvFile (List<BalanceMetricDto> balanceList);
}
