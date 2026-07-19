package com.badwallet.application.strategy;

public record PaymentResult(
        boolean successful,
        String reference,
        String rawResponse,
        String message
) {

    public static PaymentResult success(
            String reference,
            String rawResponse
    ) {
        return new PaymentResult(
                true,
                reference,
                rawResponse,
                "Paiement effectué avec succès."
        );
    }

    public static PaymentResult failure(String message) {
        return new PaymentResult(
                false,
                null,
                null,
                message
        );
    }
}