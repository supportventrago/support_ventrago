package ru.egartech.balancepredictionservice.client.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import ru.egartech.balancepredictionservice.client.MailClient;
import ru.egartech.balancepredictionservice.exception.MailException;
import ru.egartech.balancepredictionservice.model.mail.MailContextModel;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class MailClientImpl implements MailClient {

    private final JavaMailSender emailSender;
    private final SpringTemplateEngine templateEngine;

    @Override
    public void sendMail(MailContextModel mailContextModel) {
        log.debug("Начало процесса отправки письма");
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper mimeMessageHelper;
        try {
            log.debug("Начало процесса формирования тела письма");
            mimeMessageHelper = new MimeMessageHelper(message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name());
            Context context = new Context();
            context.setVariables(mailContextModel.getContext());
            String emailContent = templateEngine.process(mailContextModel.getTemplateLocation(), context);
            mimeMessageHelper.setFrom(mailContextModel.getFrom());
            mimeMessageHelper.setTo(mailContextModel.getTo().toArray(String[]::new));
            mimeMessageHelper.setCc(mailContextModel.getCc().toArray(String[]::new));
            mimeMessageHelper.setBcc(mailContextModel.getBcc().toArray(String[]::new));
            mimeMessageHelper.setSubject(mailContextModel.getSubject());
            mimeMessageHelper.setText(emailContent, true);
            log.debug("Письмо сформировано успешно");
            log.debug("Кому: {}", mailContextModel.getTo());
            log.debug("Копия: {}", mailContextModel.getCc());
            log.debug("Тема: {}", mailContextModel.getSubject());
            log.debug("Тело письма:\n{}", emailContent);
        } catch (MessagingException e) {
            throw new MailException(e.getMessage());
        }
        emailSender.send(message);
        log.debug("Письмо успешно отправлено");
    }
}
