package com.badwallet.application.strategy;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.badwallet.domain.enums.PaymentMethod;

@Component
public class CryptoPaymentStrategy
        implements PaymentStrategy {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.CRYPTO;
    }

    @Override
    public PaymentResult process(
            BigDecimal amount,
            String currency,
            String paymentToken
    ) {
        String reference = "DEP-CRYPTO-"
                + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();

        String rawResponse = """
                {
                  "status": "simulated_success",
                  "method": "CRYPTO"
                }
                """;

        return PaymentResult.success(
                reference,
                rawResponse
        );
    }
}