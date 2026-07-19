package com.badwallet.application.command;

import java.math.BigDecimal;

public record CreateWalletCommand(
        String email,
        String phoneNumber,
        BigDecimal initialBalance,
        String code,
        String currency
) {

    public CreateWalletCommand {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "L'email est obligatoire."
            );
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de téléphone est obligatoire."
            );
        }

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Le code du portefeuille est obligatoire."
            );
        }

        if (initialBalance != null
                && initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le solde initial doit être positif ou nul."
            );
        }

        email = email.trim();
        phoneNumber = phoneNumber.trim();
        code = code.trim();
        currency = currency == null || currency.isBlank()
                ? "XOF"
                : currency.trim().toUpperCase();

        initialBalance = initialBalance == null
                ? BigDecimal.ZERO
                : initialBalance;
    }
}