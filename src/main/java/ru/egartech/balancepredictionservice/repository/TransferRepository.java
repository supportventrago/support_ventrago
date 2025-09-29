package ru.egartech.balancepredictionservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.TransferStatus;
import ru.egartech.balancepredictionservice.entity.TransferEntity;

import java.util.List;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<TransferEntity, UUID> {

    @Query("from TransferEntity t where t.balanceProvider = :balanceProvider and t.status in :statuses")
    List<TransferEntity> findAllByParams(BalanceProvider balanceProvider, List<TransferStatus> statuses);

}
