package ru.egartech.balancepredictionservice.utils;

public class MessageUtilService {
    public static String createExceptionHttpErrorText(String baseUrl, String path, String statusCode) {
        return String.format("Внешний сервис - %s%s код ошибки - %s", baseUrl, path, statusCode);
    }
    public static String createExceptionRetryText(String baseUrl, String path, String retrySignal) {
        return String.format("Внешний сервис %s%s не отвечает после попыток: %s",  baseUrl, path, retrySignal);
    }
    public static String createExceptionResponseEmptyText(String baseUrl, String path) {
        return String.format("Внешний сервис %s%s вернул пустой ответ",  baseUrl, path);
    }
}
