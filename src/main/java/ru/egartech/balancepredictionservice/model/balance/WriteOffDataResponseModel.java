package ru.egartech.balancepredictionservice.model.balance;

import lombok.Data;
import ru.egartech.balancepredictionservice.model.pagination.PaginationModel;

import java.util.List;

@Data
public class WriteOffDataResponseModel {
    private List<MetricModel> metricList;
    private PaginationModel pagination;

    public String toString10Elements() {
        return "BalanceDataResponseModel{" +
                "balanceList=" + metricList.stream().limit(10).toList() +
                ", pagination=" + pagination +
                '}';
    }
}

