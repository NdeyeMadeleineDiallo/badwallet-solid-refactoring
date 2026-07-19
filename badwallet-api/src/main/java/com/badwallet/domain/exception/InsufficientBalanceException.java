package com.badwallet.domain.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(
            BigDecimal availableBalance,
            BigDecimal requiredAmount
    ) {
        super(
                "Solde insuffisant. Solde disponible : "
                        + availableBalance
                        + ", montant requis : "
                        + requiredAmount
        );
    }
}