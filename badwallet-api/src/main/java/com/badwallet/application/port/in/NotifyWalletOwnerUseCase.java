package com.badwallet.application.port.in;

public interface NotifyWalletOwnerUseCase {

    void notifyOwner(
            String codeWallet,
            String message
    );
}