package ru.egartech.balancepredictionservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.egartech.balancepredictionservice.client.MailClient;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.mapper.MailMapper;
import ru.egartech.balancepredictionservice.model.mail.MailContextModel;
import ru.egartech.balancepredictionservice.service.impl.MailServiceImpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class})
public class MailServiceTest {

    @Mock
    private MailClient mailClient;
    @Mock
    private MailMapper mailMapper;

    @InjectMocks
    private MailServiceImpl mailService;

    @Test
    void getMetrics_happyPath() {
        PredictionDto predictionDto = new PredictionDto();

        when(mailMapper.mapDtoToModel(any(), any(), any(), any())).thenReturn(new MailContextModel());

        mailService.sendMail(predictionDto);

        verify(mailMapper, times(1)).mapDtoToModel(any(), any(), any(), any());
        verify(mailClient, times(1)).sendMail(any());
    }

}
