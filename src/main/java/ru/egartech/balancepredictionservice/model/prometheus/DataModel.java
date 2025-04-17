package ru.egartech.balancepredictionservice.model.prometheus;

import lombok.Data;

import java.util.List;

@Data
public class DataModel {
    private ResultTypeModelEnum resultType;
    private List<ResultModel> result;
}
