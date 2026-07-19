package com.badwallet.infrastructure.adapter.notification;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.badwallet.application.port.out.SmsSenderPort;
import com.badwallet.application.port.out.TransactionAuditPort;
import com.badwallet.domain.event.TransactionCompletedEvent;

@Component
public class NotificationListener {

    private final SmsSenderPort smsSenderPort;
    private final TransactionAuditPort transactionAuditPort;

    public NotificationListener(
            SmsSenderPort smsSenderPort,
            TransactionAuditPort transactionAuditPort
    ) {
        this.smsSenderPort = smsSenderPort;
        this.transactionAuditPort = transactionAuditPort;
    }

    @Async
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handle(TransactionCompletedEvent event) {

        smsSenderPort.sendSms(
                event.phoneNumber(),
                buildMessage(event)
        );

        /*
         * Pour un transfert, l'événement du destinataire
         * ne doit pas créer un deuxième audit MongoDB.
         */
        if (event.reference() != null
                && !event.reference().isBlank()) {

            transactionAuditPort.logTransaction(
                    event.walletId(),
                    event.transactionType(),
                    event.amount().toPlainString(),
                    "SUCCESS",
                    event.rawResponse(),
                    event.reference()
            );
        }
    }

    private String buildMessage(
            TransactionCompletedEvent event
    ) {
        return "Votre opération "
                + event.transactionType()
                + " d'un montant de "
                + event.amount()
                + " FCFA a été effectuée avec succès."
                + (
                    event.reference() != null
                    && !event.reference().isBlank()
                        ? " Référence : " + event.reference()
                        : ""
                );
    }
}