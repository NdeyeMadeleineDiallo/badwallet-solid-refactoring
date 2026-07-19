package com.badwallet.presentation.request;

import java.math.BigDecimal;

public record CreateWalletRequest(
        String email,
        String phoneNumber,
        BigDecimal initialBalance,
        String code,
        String currency
) {
}