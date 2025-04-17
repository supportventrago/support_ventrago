package ru.egartech.balancepredictionservice.model.prometheus;

import lombok.Data;

@Data
public class MetricModel {
    private String __name__;
    private String job;
    private String instance;
}
