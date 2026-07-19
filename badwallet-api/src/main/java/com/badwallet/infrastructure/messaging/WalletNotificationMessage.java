package com.badwallet.infrastructure.messaging;

public record WalletNotificationMessage(
        String codeWallet,
        String message
) {
}