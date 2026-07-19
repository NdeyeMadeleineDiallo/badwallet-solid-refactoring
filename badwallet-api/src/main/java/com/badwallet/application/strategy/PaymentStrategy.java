package com.badwallet.application.strategy;

import java.math.BigDecimal;

import com.badwallet.domain.enums.PaymentMethod;

public interface PaymentStrategy {

    PaymentMethod supportedMethod();

    PaymentResult process(
            BigDecimal amount,
            String currency,
            String paymentToken
    );
}