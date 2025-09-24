package ru.egartech.balancepredictionservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "transaction")
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class TransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transaction_sequence")
    @SequenceGenerator(name="transaction_sequence",sequenceName="transaction_sequence", allocationSize = 100)
    @Column(name = "id")
    private Long id;

    @Column(name = "value")
    private Long value;

    @Column(name = "time")
    private LocalDateTime time;

    @Column(name = "balance_provider")
    @Enumerated(EnumType.STRING)
    private BalanceProvider balanceProvider;
}
