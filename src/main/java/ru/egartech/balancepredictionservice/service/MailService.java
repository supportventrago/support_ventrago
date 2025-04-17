package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.PredictionDto;

public interface MailService {
    void sendMail(PredictionDto balance);
}
