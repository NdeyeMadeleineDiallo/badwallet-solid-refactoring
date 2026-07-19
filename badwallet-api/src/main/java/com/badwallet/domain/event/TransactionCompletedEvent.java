package com.badwallet.domain.event;

import java.math.BigDecimal;

public record TransactionCompletedEvent(

        Long walletId,

        String phoneNumber,

        String transactionType,

        BigDecimal amount,

        String reference,

        String rawResponse

) {
}