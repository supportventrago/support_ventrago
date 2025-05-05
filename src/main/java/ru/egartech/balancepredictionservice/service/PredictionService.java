package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;

import java.util.List;

public interface PredictionService {

    BalanceDto createPrediction(List<BalanceMetricDto> balanceDtos, long countHoursPrediction);

}
