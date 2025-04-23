package ru.egartech.balancepredictionservice.model.pagination;

import lombok.Data;

/**
 * Объект пагинации
 */
@Data
public class PaginationModel {
  private Integer pageIndex;
  private Integer sizePage;
  private Integer totalPages;
}

