package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.PredictionDto;

import java.util.List;

public interface PredictionService {

    PredictionDto createPrediction(List<BalanceDto> balanceDtos);

}
