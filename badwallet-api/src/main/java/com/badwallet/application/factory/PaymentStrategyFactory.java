package com.badwallet.application.factory;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.badwallet.application.strategy.PaymentStrategy;
import com.badwallet.domain.enums.PaymentMethod;
import com.badwallet.domain.exception.UnsupportedPaymentMethodException;

@Component
public class PaymentStrategyFactory {

    private final Map<PaymentMethod, PaymentStrategy> strategies;

    public PaymentStrategyFactory(
            List<PaymentStrategy> paymentStrategies
    ) {
        this.strategies = new EnumMap<>(PaymentMethod.class);

        for (PaymentStrategy strategy : paymentStrategies) {
            PaymentStrategy previous = strategies.put(
                    strategy.supportedMethod(),
                    strategy
            );

            if (previous != null) {
                throw new IllegalStateException(
                        "Plusieurs stratégies configurées pour : "
                                + strategy.supportedMethod()
                );
            }
        }
    }

    public PaymentStrategy getStrategy(
            PaymentMethod paymentMethod
    ) {
        PaymentStrategy strategy = strategies.get(paymentMethod);

        if (strategy == null) {
            throw new UnsupportedPaymentMethodException(
                    paymentMethod != null
                            ? paymentMethod.name()
                            : "null"
            );
        }

        return strategy;
    }
}