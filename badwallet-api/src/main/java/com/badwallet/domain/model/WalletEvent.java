package com.badwallet.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import com.badwallet.domain.enums.EventStatus;
import com.badwallet.domain.enums.WalletEventType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "wallet_events",
        indexes = {
                @Index(
                        name = "idx_wallet_events_wallet_created",
                        columnList = "wallet_id, created_at"
                )
        }
)
public class WalletEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "wallet_id",
            nullable = false
    )
    private Long walletId;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "event_type",
            nullable = false
    )
    private WalletEventType eventType;

    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal amount;

    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal fees;

    @Column(length = 1000)
    private String metadata;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    protected WalletEvent() {
        // Constructeur obligatoire pour JPA
    }

    public WalletEvent(
            Long id,
            Long walletId,
            WalletEventType eventType,
            BigDecimal amount,
            BigDecimal fees,
            String metadata,
            EventStatus status,
            Instant createdAt
    ) {
        this.id = id;
        this.walletId = Objects.requireNonNull(
                walletId,
                "L'identifiant du portefeuille est obligatoire."
        );
        this.eventType = Objects.requireNonNull(
                eventType,
                "Le type d'événement est obligatoire."
        );
        this.amount = validateNonNegative(
                amount,
                "Le montant ne peut pas être négatif."
        );
        this.fees = validateNonNegative(
                fees,
                "Les frais ne peuvent pas être négatifs."
        );
        this.metadata = metadata;
        this.status = Objects.requireNonNull(
                status,
                "Le statut est obligatoire."
        );
        this.createdAt = createdAt == null
                ? Instant.now()
                : createdAt;
    }

    public static WalletEvent success(
            Long walletId,
            WalletEventType eventType,
            BigDecimal amount,
            BigDecimal fees,
            String metadata
    ) {
        return new WalletEvent(
                null,
                walletId,
                eventType,
                amount,
                fees,
                metadata,
                EventStatus.SUCCESS,
                Instant.now()
        );
    }

    public static WalletEvent failure(
            Long walletId,
            WalletEventType eventType,
            BigDecimal amount,
            BigDecimal fees,
            String metadata
    ) {
        return new WalletEvent(
                null,
                walletId,
                eventType,
                amount,
                fees,
                metadata,
                EventStatus.FAILED,
                Instant.now()
        );
    }

    public boolean isSuccessful() {
        return status == EventStatus.SUCCESS;
    }

    private static BigDecimal validateNonNegative(
            BigDecimal value,
            String message
    ) {
        BigDecimal normalized = value == null
                ? BigDecimal.ZERO
                : value;

        if (normalized.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(message);
        }

        return normalized;
    }

    public Long getId() {
        return id;
    }

    public Long getWalletId() {
        return walletId;
    }

    public WalletEventType getEventType() {
        return eventType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getFees() {
        return fees;
    }

    public String getMetadata() {
        return metadata;
    }

    public EventStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}