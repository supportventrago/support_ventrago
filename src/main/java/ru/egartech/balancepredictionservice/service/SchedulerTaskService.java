package ru.egartech.balancepredictionservice.service;

/**
 * Сервис для работы с регулярными задачами
 */
public interface SchedulerTaskService {

    /**
     * Метод старта задачи прогноза баланса счета в Альфа банке
     */
    void checkBalanceAlfaJob();

    /**
     * Метод старта задачи запуска заполнения календаря на следующий год
     */
    void fillProductionCalendarJob();

    /**
     * Метод старта задачи запуска заполнения календаря на текущий год
     */
    void fillProductionCalendarFromCurrentYearJob();

    /**
     * Метод старта задачи периодического получения исторических транзакций списаний со счета Альфа банка
     */
    void getPeriodicalTransactionAlfaJob();

    /**
     * Метод старта задачи разового получения исторических транзакций списаний со счета Альфа банка
     */
    void fillOldTransactionAlfaJob();

    /**
     * Метод старта задачи получения статуса перевода через сервис интеграции с Альфа банком
     */
    void checkTransferStatusAlfaJob();

    /**
     * Метод разового старта задачи при старте приложения
     */
    void startServiceJob();

}
