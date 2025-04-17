package ru.egartech.balancepredictionservice.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.egartech.balancepredictionservice.dto.PredictionDto;
import ru.egartech.balancepredictionservice.model.mail.MailContextModel;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface MailMapper {

    String MAP_TO_STRING_OBJECT_MAP = "mapToStringObjectMap";
    String MAIL_SUBJECT = "Тема письма";
    String MAIL_TEMPLATE = "mail_template";
    char BIG_DECIMAL_SEPARATOR = ' ';
    String BIG_DECIMAL_PATTERN = "#,###.00";

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "from", source = "emailAddressFrom")
    @Mapping(target = "to", source = "emailAddressTo")
    @Mapping(target = "cc", source = "emailAddressCopyTo")
    @Mapping(target = "subject", expression = "java( MAIL_SUBJECT )")
    @Mapping(target = "templateLocation", expression = "java( MAIL_TEMPLATE )")
    @Mapping(target = "context", source = "dto", qualifiedByName = MAP_TO_STRING_OBJECT_MAP)
    MailContextModel mapDtoToModel(PredictionDto dto, String emailAddressFrom, List<String> emailAddressTo, List<String> emailAddressCopyTo);

    @Named(MAP_TO_STRING_OBJECT_MAP)
    default Map<String, Object> mapToStringObjectMap(PredictionDto dto) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator(BIG_DECIMAL_SEPARATOR);
        DecimalFormat customFormatter = new DecimalFormat(BIG_DECIMAL_PATTERN, symbols);

        Map<String, Object> result = new HashMap<>();
        result.put("currentBalance", customFormatter.format(dto.getCurrentBalance()));
        result.put("predictionBalance", customFormatter.format(dto.getPredictionBalance()));
        result.put("precision", dto.getPrecision());
        result.put("delta", customFormatter.format(dto.getDelta()));
        return result;
    }
}
