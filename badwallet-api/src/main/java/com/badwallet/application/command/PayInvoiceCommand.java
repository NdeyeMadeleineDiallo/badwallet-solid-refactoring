package com.badwallet.application.command;

import java.math.BigDecimal;

public record PayInvoiceCommand(
        String phoneNumber,
        String serviceName,
        BigDecimal amount,
        String externalReference
) {

    public PayInvoiceCommand {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de téléphone est obligatoire."
            );
        }

        if (serviceName == null || serviceName.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du service est obligatoire."
            );
        }

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant du paiement doit être strictement positif."
            );
        }

        phoneNumber = phoneNumber.trim();
        serviceName = serviceName.trim().toUpperCase();
    }

    public static PayInvoiceCommand of(
            String phoneNumber,
            String serviceName,
            BigDecimal amount
    ) {
        return new PayInvoiceCommand(
                phoneNumber,
                serviceName,
                amount,
                null
        );
    }
}