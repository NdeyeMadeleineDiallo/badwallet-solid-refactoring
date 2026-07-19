package com.paymentservice.application.message;

public record WalletNotificationMessage(
        String codeWallet,
        String message
) {

    public WalletNotificationMessage {
        if (codeWallet == null || codeWallet.isBlank()) {
            throw new IllegalArgumentException(
                    "Le code du portefeuille est obligatoire."
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Le message de notification est obligatoire."
            );
        }

        codeWallet = codeWallet.trim();
        message = message.trim();
    }
}