package ru.egartech.balancepredictionservice.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@Component
@ConfigurationProperties(prefix = "application.external-service.production-calendar.risk-coefficient")
public class RiskCoefficientProperties {

    private String manualRiskMap;
    private BigDecimal workdayRisk;
    private BigDecimal nonWorkdayRisk;
    private BigDecimal nearNonWorkdayRisk;
    private BigDecimal twoDaysBeforeAndLaterNonWorkdayRisk;

    public Map<String, BigDecimal> getManualRiskMap() {
        return Arrays.stream(manualRiskMap.split(";"))
                .map(String::trim)
                .collect(Collectors.toMap(
                        o -> o.split(",")[0].trim(),
                        o -> BigDecimal.valueOf(Double.parseDouble(o.split(",")[1].trim())))
                );
    }
}