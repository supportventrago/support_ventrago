package ru.egartech.balancepredictionservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.entity.BalanceEntity;

import java.util.Optional;
import java.util.UUID;

public interface BalanceRepository extends JpaRepository<BalanceEntity, UUID> {
    Optional<BalanceEntity> findFirstByBalanceProviderOrderByTimestampDesc(BalanceProvider balanceProvider);
}
