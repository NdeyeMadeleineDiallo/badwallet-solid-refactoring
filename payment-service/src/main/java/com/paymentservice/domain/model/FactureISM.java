package com.paymentservice.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "factures_ism")
public class FactureISM extends Facture {

    protected FactureISM() {
        // Constructeur obligatoire pour JPA
    }

    public FactureISM(
            String reference,
            String codeWallet,
            BigDecimal montant,
            String mois,
            LocalDate dateLimitePaiement,
            boolean payee
    ) {
        super(
                reference,
                codeWallet,
                montant,
                mois,
                dateLimitePaiement,
                payee
        );
    }
}