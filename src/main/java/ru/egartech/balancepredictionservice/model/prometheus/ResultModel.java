package ru.egartech.balancepredictionservice.model.prometheus;

import lombok.Data;

import java.util.List;

@Data
public class ResultModel {
    private MetricModel metric;
    private List<List<Object>> values;
}
