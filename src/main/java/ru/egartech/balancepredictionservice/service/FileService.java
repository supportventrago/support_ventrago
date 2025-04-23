package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;

import java.util.List;

public interface FileService {

    void writeToCsvFile (List<BalanceDto> balanceList);
}
