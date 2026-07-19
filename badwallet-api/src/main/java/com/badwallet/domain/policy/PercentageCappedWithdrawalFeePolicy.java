package com.badwallet.domain.policy;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

@Component
public class PercentageCappedWithdrawalFeePolicy
        implements WithdrawalFeePolicy {

    private static final BigDecimal RATE = new BigDecimal("0.01");
    private static final BigDecimal MAXIMUM_FEE =
            new BigDecimal("5000");

    @Override
    public BigDecimal calculate(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant du retrait doit être strictement positif."
            );
        }

        BigDecimal calculatedFee = amount
                .multiply(RATE)
                .setScale(2, RoundingMode.HALF_UP);

        return calculatedFee.min(MAXIMUM_FEE);
    }
}