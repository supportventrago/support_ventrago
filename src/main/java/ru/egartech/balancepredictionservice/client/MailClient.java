package ru.egartech.balancepredictionservice.client;

import ru.egartech.balancepredictionservice.model.mail.MailContextModel;

public interface MailClient {
    void sendMail(MailContextModel mailContextModel);
}
