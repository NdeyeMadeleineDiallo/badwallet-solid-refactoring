package com.badwallet.application.query;

public record BalanceQuery(
        Long walletId,
        boolean forceRecalculate
) {

    public BalanceQuery {
        if (walletId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du portefeuille est obligatoire."
            );
        }
    }

    public static BalanceQuery cached(Long walletId) {
        return new BalanceQuery(walletId, false);
    }

    public static BalanceQuery force(Long walletId) {
        return new BalanceQuery(walletId, true);
    }
}