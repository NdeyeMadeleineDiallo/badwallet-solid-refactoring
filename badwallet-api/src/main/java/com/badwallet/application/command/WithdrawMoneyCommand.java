package com.badwallet.application.command;

import java.math.BigDecimal;

public record WithdrawMoneyCommand(
        String phoneNumber,
        BigDecimal amount,
        String externalReference
) {

    public WithdrawMoneyCommand {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de téléphone est obligatoire."
            );
        }

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant du retrait doit être strictement positif."
            );
        }

        phoneNumber = phoneNumber.trim();
    }

    public static WithdrawMoneyCommand of(
            String phoneNumber,
            BigDecimal amount
    ) {
        return new WithdrawMoneyCommand(
                phoneNumber,
                amount,
                null
        );
    }
}