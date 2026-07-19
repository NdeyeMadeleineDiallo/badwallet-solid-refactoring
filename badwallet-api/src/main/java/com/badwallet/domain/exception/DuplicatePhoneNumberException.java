package com.badwallet.domain.exception;

public class DuplicatePhoneNumberException extends RuntimeException {

    public DuplicatePhoneNumberException(String phoneNumber) {
        super(
                "Un utilisateur avec ce numéro de téléphone existe déjà : "
                        + phoneNumber
        );
    }
}