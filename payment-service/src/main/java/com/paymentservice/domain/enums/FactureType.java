package com.paymentservice.domain.enums;

public enum FactureType {

    ISM,
    WOYAFAL;

    public static FactureType from(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Le type de facture est obligatoire."
            );
        }

        try {
            return FactureType.valueOf(
                    value.trim().toUpperCase()
            );
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Type de facture inconnu : " + value
            );
        }
    }
}