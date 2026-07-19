package com.badwallet.application.command;

import java.math.BigDecimal;

import com.badwallet.domain.enums.PaymentMethod;

public record DepositMoneyCommand(
        Long walletId,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String paymentToken,
        String externalReference
) {

    public DepositMoneyCommand {
        if (walletId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du portefeuille est obligatoire."
            );
        }

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant du dépôt doit être strictement positif."
            );
        }

        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                    "La méthode de paiement est obligatoire."
            );
        }
    }

    public static DepositMoneyCommand of(
            Long walletId,
            BigDecimal amount,
            PaymentMethod paymentMethod
    ) {
        return new DepositMoneyCommand(
                walletId,
                amount,
                paymentMethod,
                null,
                null
        );
    }
}