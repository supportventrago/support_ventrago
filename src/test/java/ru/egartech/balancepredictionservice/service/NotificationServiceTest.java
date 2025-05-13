package ru.egartech.balancepredictionservice.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ru.egartech.balancepredictionservice.client.NotificationServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.mapper.NotificationMapper;
import ru.egartech.balancepredictionservice.model.notification.NotificationModel;
import ru.egartech.balancepredictionservice.service.impl.NotificationServiceImpl;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
public class NotificationServiceTest {

    @Mock
    private NotificationServiceClient notificationServiceClient;
    @Mock
    private NotificationMapper notificationMapper;
    @InjectMocks
    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void sendNotification_happyPath(CapturedOutput output) {
        when(notificationMapper.mapDtoToModel(any())).thenReturn(new NotificationModel());

        notificationService.sendNotification(new BalanceDto());

        verify(notificationMapper, times(1)).mapDtoToModel(any());
        verify(notificationServiceClient, times(1)).sendNotification(any());

        List<String> logs = List.of(
                "Начало работы метода sendNotification() сервиса NotificationServiceImpl",
                "Окончание работы метода sendNotification() сервиса NotificationServiceImpl"
        );
        assertThat(output).contains(logs);
    }
}
