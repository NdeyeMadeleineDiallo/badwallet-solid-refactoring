package com.badwallet.infrastructure.client;

import java.math.BigDecimal;

public record PaymentServiceRequest(
        String serviceName,
        String phoneNumber,
        BigDecimal amount
) {
}