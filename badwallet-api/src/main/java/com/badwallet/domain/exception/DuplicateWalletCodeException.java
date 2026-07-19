package com.badwallet.domain.exception;

public class DuplicateWalletCodeException extends RuntimeException {

    public DuplicateWalletCodeException(String code) {
        super("Un portefeuille avec ce code existe déjà : " + code);
    }
}