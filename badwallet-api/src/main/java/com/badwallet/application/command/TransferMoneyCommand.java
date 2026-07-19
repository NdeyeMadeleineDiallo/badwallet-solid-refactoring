package com.badwallet.application.command;

import java.math.BigDecimal;

public record TransferMoneyCommand(
        String senderPhone,
        String receiverPhone,
        BigDecimal amount,
        String externalReference
) {

    public TransferMoneyCommand {
        if (senderPhone == null || senderPhone.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de l'expéditeur est obligatoire."
            );
        }

        if (receiverPhone == null || receiverPhone.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro du destinataire est obligatoire."
            );
        }

        if (senderPhone.trim().equals(receiverPhone.trim())) {
            throw new IllegalArgumentException(
                    "L'expéditeur et le destinataire doivent être différents."
            );
        }

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant du transfert doit être strictement positif."
            );
        }

        senderPhone = senderPhone.trim();
        receiverPhone = receiverPhone.trim();
    }

    public static TransferMoneyCommand of(
            String senderPhone,
            String receiverPhone,
            BigDecimal amount
    ) {
        return new TransferMoneyCommand(
                senderPhone,
                receiverPhone,
                amount,
                null
        );
    }
}