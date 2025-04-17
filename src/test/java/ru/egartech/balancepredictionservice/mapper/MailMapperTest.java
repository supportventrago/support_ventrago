package ru.egartech.balancepredictionservice.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.model.mail.MailContextModel;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({MockitoExtension.class})
public class MailMapperTest {

    @InjectMocks
    private MailMapperImpl mailMapper;

    @Test
    void mapDtoToModel_happyPath() {
        String EXPECTED_MAIL_SUBJECT = "Тема письма";
        String EXPECTED_MAIL_TEMPLATE = "mail_template";
        String emailAddressFrom = "from@email.com";
        List<String> emailAddressTo = List.of("to@email.com");
        List<String> emailAddressCopyTo = List.of();
        PredictionDto predictionDto = new PredictionDto();
        predictionDto.setCurrentBalance(BigDecimal.valueOf(1000000));
        predictionDto.setPredictionBalance(BigDecimal.valueOf(1500000));
        predictionDto.setDelta(BigDecimal.valueOf(500000));
        predictionDto.setStatus(PredictionDto.PredictionStatus.UP_BALANCE);
        predictionDto.setPrecision(80);
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("currentBalance", "1 000 000,00");
        expectedMap.put("predictionBalance", "1 500 000,00");
        expectedMap.put("precision", 80);
        expectedMap.put("delta", "500 000,00");

        MailContextModel actualMailContextModel = mailMapper.mapDtoToModel(predictionDto, emailAddressFrom, emailAddressTo, emailAddressCopyTo);

        assertEquals(emailAddressFrom, actualMailContextModel.getFrom());
        assertEquals(emailAddressTo, actualMailContextModel.getTo());
        assertEquals(emailAddressCopyTo, actualMailContextModel.getCc());
        assertEquals(EXPECTED_MAIL_SUBJECT, actualMailContextModel.getSubject());
        assertEquals(EXPECTED_MAIL_TEMPLATE, actualMailContextModel.getTemplateLocation());
        assertEquals(expectedMap.get("currentBalance"), actualMailContextModel.getContext().get("currentBalance"));
        assertEquals(expectedMap.get("predictionBalance"), actualMailContextModel.getContext().get("predictionBalance"));
        assertEquals(expectedMap.get("precision"), actualMailContextModel.getContext().get("precision"));
        assertEquals(expectedMap.get("delta"), actualMailContextModel.getContext().get("delta"));
    }

}
