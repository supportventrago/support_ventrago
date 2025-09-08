package ru.egartech.balancepredictionservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.model.web.BalanceResponseModel;
import ru.egartech.balancepredictionservice.service.BalancePredictionService;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class PredictionBalanceController {

    private final BalancePredictionService balancePredictionService;

    @GetMapping("/prediction-balance")
    public ResponseEntity<BalanceResponseModel> predictBalance(@RequestParam(name = "balanceProvider") BalanceProvider balanceProvider,
                                                               @RequestParam(name = "startIntervalForGetTransaction", required = false) LocalDateTime startIntervalForGetTransaction,
                                                               @RequestParam(name = "endIntervalForGetTransaction", required = false) LocalDateTime endIntervalForGetTransaction) {
        BalanceResponseModel balanceResponseModel =
                balancePredictionService.balancePredictionWeb(balanceProvider, startIntervalForGetTransaction, endIntervalForGetTransaction);
        return ResponseEntity.ok(balanceResponseModel);
    }

}
