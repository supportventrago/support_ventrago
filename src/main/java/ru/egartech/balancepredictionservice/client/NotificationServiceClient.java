package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.notification.NotificationModel;

public interface NotificationServiceClient {
    void sendNotification(NotificationModel notificationModel);
}
