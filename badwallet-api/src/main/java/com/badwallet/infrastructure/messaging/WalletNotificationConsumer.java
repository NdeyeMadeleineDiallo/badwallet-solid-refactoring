package com.badwallet.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.badwallet.application.port.in.NotifyWalletOwnerUseCase;
import com.badwallet.domain.exception.WalletNotFoundException;

@Component
public class WalletNotificationConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(
                    WalletNotificationConsumer.class
            );

    private final NotifyWalletOwnerUseCase notifyWalletOwnerUseCase;

    public WalletNotificationConsumer(
            NotifyWalletOwnerUseCase notifyWalletOwnerUseCase
    ) {
        this.notifyWalletOwnerUseCase =
                notifyWalletOwnerUseCase;
    }
     

    @RabbitListener(
        queues = "${messaging.wallet-notification.queue}"
)
public void consume(
        WalletNotificationMessage notification
) {
    log.info(
            "Notification RabbitMQ reçue pour le portefeuille {}",
            notification.codeWallet()
    );

    try {
        notifyWalletOwnerUseCase.notifyOwner(
                notification.codeWallet(),
                notification.message()
        );

        log.info(
                "Notification traitée pour le portefeuille {}",
                notification.codeWallet()
        );

    } catch (WalletNotFoundException exception) {
        /*
         * Message invalide : on le journalise sans relancer
         * l'exception afin d'éviter une boucle infinie.
         */
        log.error(
                "Notification ignorée : portefeuille {} introuvable.",
                notification.codeWallet()
        );

    } catch (Exception exception) {
        log.error(
                "Échec du traitement de la notification du portefeuille {} : {}",
                notification.codeWallet(),
                exception.getMessage()
        );

        throw exception;
    }
}
}