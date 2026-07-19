package com.badwallet.application.strategy;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.badwallet.application.port.out.PaymentGatewayPort;
import com.badwallet.domain.enums.PaymentMethod;

@Component
public class CreditCardPaymentStrategy
        implements PaymentStrategy {

    private static final String DEFAULT_TEST_TOKEN = "tok_visa";

    private final PaymentGatewayPort paymentGatewayPort;

    public CreditCardPaymentStrategy(
            PaymentGatewayPort paymentGatewayPort
    ) {
        this.paymentGatewayPort = paymentGatewayPort;
    }

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.CREDIT_CARD;
    }

    @Override
    public PaymentResult process(
            BigDecimal amount,
            String currency,
            String paymentToken
    ) {
        String token = paymentToken == null
                || paymentToken.isBlank()
                ? DEFAULT_TEST_TOKEN
                : paymentToken;

        return paymentGatewayPort.charge(
                amount,
                currency,
                token
        );
    }
}