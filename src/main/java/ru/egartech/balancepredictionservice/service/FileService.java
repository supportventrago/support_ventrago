package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.MetricDto;

import java.util.List;

public interface FileService {

    void writeToCsvFile (List<MetricDto> balanceList);
}
