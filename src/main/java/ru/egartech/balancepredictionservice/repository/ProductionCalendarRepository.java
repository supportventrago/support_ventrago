package ru.egartech.balancepredictionservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.egartech.balancepredictionservice.dto.enumeration.ProductionCalendarDayType;
import ru.egartech.balancepredictionservice.entity.ProductionCalendarEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionCalendarRepository extends JpaRepository<ProductionCalendarEntity, UUID> {

    List<ProductionCalendarEntity> findAllByDateIsBetween(LocalDate from, LocalDate to);

    @Query("from ProductionCalendarEntity pc " +
            "where pc.date between :from and :to and pc.type = :type " +
            "order by pc.date " +
            "limit 1")
    Optional<ProductionCalendarEntity> findByDateAfterAndType(LocalDate from, LocalDate to, ProductionCalendarDayType type);

    @Query("from ProductionCalendarEntity pc " +
            "where pc.date between :from and (select pc.date " +
                                                    "from ProductionCalendarEntity pc " +
                                                    "where pc.date > :from and pc.type = 'WORKDAY'" +
                                                    "order by pc.date " +
                                                    "limit 1)")
    List<ProductionCalendarEntity> findAllBetweenNowAndNextWorkday(LocalDate from);
}
