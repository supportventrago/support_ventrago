package ru.egartech.balancepredictionservice.model.pagination;

import lombok.Data;

@Data
public class PaginationModel {
  private Integer pageIndex;
  private Integer sizePage;
  private Integer totalPages;
}

