package com.badwallet.domain.exception;

public class WalletNotFoundException extends RuntimeException {

    public WalletNotFoundException(Long walletId) {
        super("Portefeuille introuvable avec l'identifiant : " + walletId);
    }

    public WalletNotFoundException(String phoneNumber) {
        super("Portefeuille introuvable pour le numéro : " + phoneNumber);
    }
}