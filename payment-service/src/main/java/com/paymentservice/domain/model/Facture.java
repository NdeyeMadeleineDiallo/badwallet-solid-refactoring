package com.paymentservice.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Facture {

    @Id
    @Column(nullable = false, updatable = false)
    private String reference;

    @Column(name = "code_wallet", nullable = false)
    private String codeWallet;

    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal montant;

    @Column(nullable = false)
    private String mois;

    @Column(
            name = "date_limite_paiement",
            nullable = false
    )
    private LocalDate dateLimitePaiement;

    @Column(nullable = false)
    private boolean payee;

    protected Facture() {
        // Constructeur obligatoire pour JPA
    }

    protected Facture(
            String reference,
            String codeWallet,
            BigDecimal montant,
            String mois,
            LocalDate dateLimitePaiement,
            boolean payee
    ) {
        this.reference = requireText(
                reference,
                "La référence de la facture est obligatoire."
        );

        this.codeWallet = requireText(
                codeWallet,
                "Le code du portefeuille est obligatoire."
        );

        this.montant = requirePositiveAmount(montant);

        this.mois = requireText(
                mois,
                "Le mois de facturation est obligatoire."
        );

        this.dateLimitePaiement = Objects.requireNonNull(
                dateLimitePaiement,
                "La date limite de paiement est obligatoire."
        );

        this.payee = payee;
    }

    public void marquerCommePayee() {
        if (payee) {
            throw new IllegalStateException(
                    "La facture " + reference + " est déjà payée."
            );
        }

        this.payee = true;
    }

    public void verifierAppartenance(String walletCode) {
        if (walletCode == null
                || !codeWallet.equals(walletCode.trim())) {
            throw new IllegalArgumentException(
                    "La facture "
                            + reference
                            + " n'appartient pas au portefeuille "
                            + walletCode
            );
        }
    }

    public boolean estImpayee() {
        return !payee;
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

    private static BigDecimal requirePositiveAmount(
            BigDecimal amount
    ) {
        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant de la facture doit être strictement positif."
            );
        }

        return amount;
    }

    public String getReference() {
        return reference;
    }

    public String getCodeWallet() {
        return codeWallet;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public String getMois() {
        return mois;
    }

    public LocalDate getDateLimitePaiement() {
        return dateLimitePaiement;
    }

    public boolean isPayee() {
        return payee;
    }
}