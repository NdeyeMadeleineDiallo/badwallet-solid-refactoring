package com.badwallet.domain.exception;

public class ExternalPaymentException extends RuntimeException {

    public ExternalPaymentException(String message) {
        super(message);
    }

    public ExternalPaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}