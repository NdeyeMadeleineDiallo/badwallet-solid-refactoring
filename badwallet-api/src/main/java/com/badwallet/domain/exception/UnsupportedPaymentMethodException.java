package com.badwallet.domain.exception;

public class UnsupportedPaymentMethodException extends RuntimeException {

    public UnsupportedPaymentMethodException(String paymentMethod) {
        super("Méthode de paiement non supportée : " + paymentMethod);
    }
}