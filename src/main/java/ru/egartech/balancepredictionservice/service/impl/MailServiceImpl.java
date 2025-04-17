package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.egartech.balancepredictionservice.client.MailClient;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.mapper.MailMapper;
import ru.egartech.balancepredictionservice.model.mail.MailContextModel;
import ru.egartech.balancepredictionservice.service.MailService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailServiceImpl implements MailService {

    @Value("${spring.mail.username}")
    private String emailAddressFrom;
    @Value("${application.mail.send-to}")
    private List<String> emailAddressTo;
    @Value("${application.mail.send-cc}")
    private List<String> emailAddressCopyTo;

    private final MailClient mailClient;
    private final MailMapper mailMapper;

    @Override
    public void sendMail(PredictionDto prediction) {
        log.debug("Начало работы метода sendMail() сервиса MailServiceImpl");
        MailContextModel mailContextModel
                = mailMapper.mapDtoToModel(prediction, emailAddressFrom, emailAddressTo, emailAddressCopyTo);
        mailClient.sendMail(mailContextModel);
        log.debug("Окончание работы метода sendMail() сервиса MailServiceImpl");
    }
}
