package ru.egartech.balancepredictionservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "balance")
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class BalanceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "balance_provider")
    @Enumerated(EnumType.STRING)
    private BalanceProvider balanceProvider;

    @Column(name = "current_balance")
    private Long currentBalance;

    @Column(name = "prediction_balance")
    private Long predictionBalance;

    @Column(name = "balance_replenishment")
    private Long balanceReplenishment;

    @Column(name = "count_hours_prediction")
    private Integer countHoursPrediction;

    @Column(name = "prediction_status")
    @Enumerated(EnumType.STRING)
    private PredictionStatus predictionStatus;

    @Column(name = "precision_percentage")
    private Integer precisionPercentage;

    @Column(name = "timestamp")
    @CreatedDate
    private LocalDateTime timestamp;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @OneToOne(mappedBy = "predictedBalance", cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    private TransferEntity transfer;
}
