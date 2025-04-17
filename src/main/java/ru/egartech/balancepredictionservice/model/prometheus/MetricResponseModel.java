package ru.egartech.balancepredictionservice.model.prometheus;

import lombok.Data;

import java.util.List;

@Data
public class MetricResponseModel {
    private StatusModelEnum status;
    private DataModel data;
    private String errorType;
    private String error;
    private List<String> warnings;
    private List<String> infos;
}
