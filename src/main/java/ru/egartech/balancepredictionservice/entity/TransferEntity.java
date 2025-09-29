package ru.egartech.balancepredictionservice.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import ru.egartech.balancepredictionservice.dto.enumeration.AccountType;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.TransferStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "transfer")
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class TransferEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "balance_provider")
    @Enumerated(EnumType.STRING)
    private BalanceProvider balanceProvider;
    @Column(name = "transfer_id")
    private UUID transferId;
    @Column(name = "from_account")
    @Enumerated(EnumType.STRING)
    private AccountType from;
    @Column(name = "to_account")
    @Enumerated(EnumType.STRING)
    private AccountType to;
    @Column(name = "amount")
    private Long amount;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @OneToOne(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinColumn(name = "predicted_balance_id")
    private BalanceEntity predictedBalance;

    @Column(name = "created_date", nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdDate;
    @Column(name = "modified_date")
    @LastModifiedDate
    private LocalDateTime modifiedDate;
    @Version
    @Column(name = "version")
    private int version;

}
