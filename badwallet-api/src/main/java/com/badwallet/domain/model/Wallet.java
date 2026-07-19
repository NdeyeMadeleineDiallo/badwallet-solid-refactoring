package com.badwallet.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

import com.badwallet.domain.exception.InsufficientBalanceException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "wallets")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "owner_id",
            nullable = false
    )
    private User owner;

    @Column(nullable = false, length = 10)
    private String currency;

    /**
     * Projection persistée du solde.
     * La source de vérité reste le flux WalletEvent.
     */
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal balance;

    @Column(
            nullable = false,
            unique = true
    )
    private String code;

    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    @Version
    private Long version;

    protected Wallet() {
        // Constructeur obligatoire pour JPA
    }

    public Wallet(
            Long id,
            User owner,
            String currency,
            BigDecimal balance,
            String code,
            String profilePictureUrl
    ) {
        this.id = id;
        this.owner = Objects.requireNonNull(
                owner,
                "Le propriétaire est obligatoire."
        );
        this.currency = normalizeCurrency(currency);
        this.balance = validateBalance(balance);
        this.code = requireText(
                code,
                "Le code du portefeuille est obligatoire."
        );
        this.profilePictureUrl = profilePictureUrl;
    }

    public static Wallet create(
            User owner,
            String currency,
            BigDecimal initialBalance,
            String code
    ) {
        return new Wallet(
                null,
                owner,
                currency,
                initialBalance,
                code,
                null
        );
    }

    public void updateBalance(BigDecimal newBalance) {
        this.balance = validateBalance(newBalance);
    }

    public void updateProfilePicture(String profilePictureUrl) {
        this.profilePictureUrl = requireText(
                profilePictureUrl,
                "L'URL de la photo est obligatoire."
        );
    }

    public void ensureSufficientBalance(BigDecimal amount) {
        requirePositive(
                amount,
                "Le montant doit être strictement positif."
        );

        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    balance,
                    amount
            );
        }
    }

    private static BigDecimal validateBalance(
            BigDecimal balance
    ) {
        BigDecimal normalized = balance == null
                ? BigDecimal.ZERO
                : balance;

        if (normalized.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le solde ne peut pas être négatif."
            );
        }

        return normalized;
    }

    private static void requirePositive(
            BigDecimal amount,
            String message
    ) {
        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    private static String normalizeCurrency(
            String currency
    ) {
        if (currency == null || currency.isBlank()) {
            return "XOF";
        }

        return currency.trim().toUpperCase();
    }

    private static String requireText(
            String value,
            String message
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }

        return value.trim();
    }

    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCode() {
        return code;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Wallet other)) {
            return false;
        }

        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}