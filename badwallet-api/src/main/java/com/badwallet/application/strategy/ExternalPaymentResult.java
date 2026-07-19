package com.badwallet.application.strategy;

public record ExternalPaymentResult(
        boolean successful,
        String reference,
        String rawResponse,
        String message
) {

    public static ExternalPaymentResult success(
            String reference,
            String rawResponse
    ) {
        return new ExternalPaymentResult(
                true,
                reference,
                rawResponse,
                "Paiement externe effectué avec succès."
        );
    }

    public static ExternalPaymentResult failure(
            String message
    ) {
        return new ExternalPaymentResult(
                false,
                null,
                null,
                message
        );
    }
}