package com.badwallet.domain.enums;

//cet enum evite les chaines libres comme "CREDIT_CARD" OU "PAYPAL"

public enum PaymentMethod {
    CREDIT_CARD,
    PAYPAL,
    CRYPTO
}