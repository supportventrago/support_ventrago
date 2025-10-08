package ru.egartech.balancepredictionservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.egartech.balancepredictionservice.dto.TransactionAggregateDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.entity.TransactionEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    @Query(nativeQuery = true, value =
            "SELECT " +
            "    TO_TIMESTAMP(FLOOR(EXTRACT(EPOCH FROM time) / :intervalSeconds) * :intervalSeconds + :intervalSeconds) at time zone 'UTC' as interval_end, " +
            "    SUM(value) " +
            "FROM transaction " +
            "WHERE balance_provider = :balanceProvider AND time BETWEEN :startTime AND :endTime " +
            "GROUP BY interval_end " +
            "ORDER BY interval_end;")
    List<TransactionAggregateDto> findAllByParamsWithAggregate(
            @Param("balanceProvider") String balanceProvider,
            @Param("startTime") LocalDateTime from,
            @Param("endTime") LocalDateTime to,
            @Param("intervalSeconds") int step);

    @Query("select count(t) " +
            "from TransactionEntity t " +
            "where t.balanceProvider = :balanceProvider and t.time between :start and :end")
    long countByParams(BalanceProvider balanceProvider, LocalDateTime start, LocalDateTime end);

    @Query("from TransactionEntity t where t.balanceProvider = :balanceProvider order by t.time desc limit 1")
    Optional<TransactionEntity> findLastTransaction(BalanceProvider balanceProvider);

}
