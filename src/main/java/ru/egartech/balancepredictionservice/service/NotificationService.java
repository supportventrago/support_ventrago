package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.PredictionDto;

public interface NotificationService {
    void sendNotification(PredictionDto balance);
}
