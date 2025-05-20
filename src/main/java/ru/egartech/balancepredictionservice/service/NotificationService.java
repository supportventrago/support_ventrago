package ru.egartech.balancepredictionservice.service;

import ru.egartech.balancepredictionservice.dto.BalanceDto;

/**
 * Сервис отправки уведомлений
 */
public interface NotificationService {

    /**
     * Метод отправки уведомлений о необходимости пополнить баланс в соответствии с прогнозным значением
     *
     * @param balance объект прогнозного значения баланса
     */
    void sendNotification(BalanceDto balance);
}
