package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;

public interface NotificationService {
    void sendNotification(BalanceDto balance);
}
