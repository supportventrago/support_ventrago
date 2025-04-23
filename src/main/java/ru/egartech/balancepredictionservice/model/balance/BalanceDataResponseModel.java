package ru.egartech.balancepredictionservice.model.balance;

import lombok.Data;
import ru.egartech.balancepredictionservice.model.pagination.PaginationModel;

import java.util.List;

/**
 * Data
 */
@Data
public class BalanceDataResponseModel {
  private List<BalanceModel> balanceList;
  private PaginationModel pagination;
}

