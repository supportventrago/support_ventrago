package ru.egartech.balancepredictionservice.service;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Утилитный сервис для работы с кроном
 */
public interface SchedulerUtilService {

    /**
     * Метод получения продолжительности интервала крона по его текстовому описанию
     * генерирует RuntimeException в случае невозможности работы с кроном
     *
     * @param cron строка, описывающая крон
     * @return объект продолжительности интервала крона
     */
    Duration getDurationByCron(String cron);

    /**
     * Метод получения предыдущей даты срабатывания крона от текущего времени
     * (в том числе и дату потенциального срабатывания крона перед стартом приложения)
     *
     * @param cron строка, описывающая крон
     * @return объект даты-времени срабатывания крона
     */
    LocalDateTime getPrevTimeFromCurrentByCron(String cron);

    /**
     * Метод получения следующей даты срабатывания крона от переданного времени
     *
     * @param cron строка, описывающая крон
     * @param time дата-время, от которой необходимо получить следующее срабатывание крона
     * @return объект даты-времени срабатывания крона
     */
    LocalDateTime getNextTimeFromTimeByCron(String cron, LocalDateTime time);

}
