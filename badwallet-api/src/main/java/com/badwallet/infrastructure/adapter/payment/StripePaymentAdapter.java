package com.badwallet.infrastructure.adapter.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.badwallet.application.port.out.PaymentGatewayPort;
import com.badwallet.application.strategy.PaymentResult;
import com.badwallet.domain.exception.ExternalPaymentException;
import com.stripe.Stripe;
import com.stripe.model.Charge;

@Component
public class StripePaymentAdapter
        implements PaymentGatewayPort {

    private final String stripeSecretKey;

    public StripePaymentAdapter(
            @Value("${stripe.secret.key}") String stripeSecretKey
    ) {
        this.stripeSecretKey = stripeSecretKey;
    }

    @Override
    public PaymentResult charge(
            BigDecimal amount,
            String currency,
            String token
    ) {
        validateInput(amount, currency, token);

        try {
            Stripe.apiKey = stripeSecretKey;

            Map<String, Object> chargeParameters = new HashMap<>();

            chargeParameters.put(
                    "amount",
                    convertToSmallestCurrencyUnit(amount)
            );
            chargeParameters.put(
                    "currency",
                    currency.toLowerCase()
            );
            chargeParameters.put("source", token);
            chargeParameters.put(
                    "description",
                    "Dépôt sur BadWallet"
            );

            Charge charge = Charge.create(chargeParameters);

            return PaymentResult.success(
                    charge.getId(),
                    charge.toJson()
            );

        } catch (Exception exception) {
            throw new ExternalPaymentException(
                    "Échec du paiement Stripe : "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    private long convertToSmallestCurrencyUnit(
            BigDecimal amount
    ) {
        return amount
                .multiply(new BigDecimal("100"))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    private void validateInput(
            BigDecimal amount,
            String currency,
            String token
    ) {
        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant Stripe doit être strictement positif."
            );
        }

        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException(
                    "La devise Stripe est obligatoire."
            );
        }

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "Le token de paiement Stripe est obligatoire."
            );
        }
    }
}