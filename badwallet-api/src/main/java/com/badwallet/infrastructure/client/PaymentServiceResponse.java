package com.badwallet.infrastructure.client;

public record PaymentServiceResponse(
        String status,
        String message,
        String paymentReference
) {

    public boolean isSuccessful() {
        return "SUCCESS".equalsIgnoreCase(status);
    }
}