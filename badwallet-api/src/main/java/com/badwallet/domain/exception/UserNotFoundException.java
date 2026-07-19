package com.badwallet.domain.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Long userId) {
        super("Utilisateur introuvable avec l'identifiant : " + userId);
    }
}