package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.client.NotificationServiceClient;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.mapper.NotificationMapper;
import ru.egartech.balancepredictionservice.model.notification.NotificationModel;
import ru.egartech.balancepredictionservice.service.NotificationService;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationServiceClient notificationServiceClient;
    private final NotificationMapper notificationMapper;

    @Override
    public void sendNotification(PredictionDto prediction) {
        log.debug("Начало работы метода sendNotification() сервиса NotificationServiceImpl");
        NotificationModel notificationModel
                = notificationMapper.mapDtoToModel(prediction);
        notificationServiceClient.sendNotification(notificationModel);
        log.debug("Окончание работы метода sendNotification() сервиса NotificationServiceImpl");
    }
}
