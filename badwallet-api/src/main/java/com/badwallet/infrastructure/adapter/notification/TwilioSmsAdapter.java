package com.badwallet.infrastructure.adapter.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.badwallet.application.port.out.SmsSenderPort;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

@Component
public class TwilioSmsAdapter implements SmsSenderPort {

    private static final Logger log =
            LoggerFactory.getLogger(TwilioSmsAdapter.class);

    private final String accountSid;
    private final String authToken;
    private final String senderNumber;

    public TwilioSmsAdapter(
            @Value("${twilio.account.sid}") String accountSid,
            @Value("${twilio.auth.token}") String authToken,
            @Value("${twilio.phone.number:+15017122661}") String senderNumber
    ) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.senderNumber = senderNumber;
    }

    @Override
    public void sendSms(String to, String message) {
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro du destinataire est obligatoire."
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Le message SMS est obligatoire."
            );
        }

        try {
            Twilio.init(accountSid, authToken);

            Message.creator(
                    new PhoneNumber(to),
                    new PhoneNumber(senderNumber),
                    message
            ).create();

            log.info("SMS envoyé avec succès au numéro {}", to);

        } catch (Exception exception) {
            /*
             * Le SMS est un traitement secondaire.
             * Son échec ne doit pas annuler la transaction métier.
             */
            log.error(
                    "Échec de l'envoi du SMS au numéro {} : {}",
                    to,
                    exception.getMessage()
            );
        }
    }
}