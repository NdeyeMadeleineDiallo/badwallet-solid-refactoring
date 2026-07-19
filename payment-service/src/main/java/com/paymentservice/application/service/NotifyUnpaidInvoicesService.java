package com.paymentservice.application.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.paymentservice.application.factory.FactureServiceFactory;
import com.paymentservice.application.message.WalletNotificationMessage;
import com.paymentservice.application.port.out.WalletNotificationPublisherPort;
import com.paymentservice.domain.model.Facture;

@Service
public class NotifyUnpaidInvoicesService {

    private final FactureServiceFactory factureServiceFactory;
    private final WalletNotificationPublisherPort notificationPublisher;

    public NotifyUnpaidInvoicesService(
            FactureServiceFactory factureServiceFactory,
            WalletNotificationPublisherPort notificationPublisher
    ) {
        this.factureServiceFactory = factureServiceFactory;
        this.notificationPublisher = notificationPublisher;
    }

    public NotificationResult notifyWallet(String codeWallet) {
        validateWalletCode(codeWallet);

        int totalCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (InvoiceService service
                : factureServiceFactory.getAllServices()) {

            List<? extends Facture> unpaidInvoices =
                    service.findAllUnpaid(codeWallet);

            totalCount += unpaidInvoices.size();

            for (Facture facture : unpaidInvoices) {
                totalAmount = totalAmount.add(
                        facture.getMontant()
                );
            }
        }

        if (totalCount == 0) {
            return new NotificationResult(
                    false,
                    0,
                    BigDecimal.ZERO,
                    "Aucune facture impayée pour ce portefeuille."
            );
        }

        String notificationMessage =
                "Cher client, vous avez "
                        + totalCount
                        + " facture(s) impayée(s) pour un montant total de "
                        + totalAmount
                        + " XOF. Veuillez les régler au plus vite.";

        notificationPublisher.publish(
                new WalletNotificationMessage(
                        codeWallet,
                        notificationMessage
                )
        );

        return new NotificationResult(
                true,
                totalCount,
                totalAmount,
                notificationMessage
        );
    }

    private void validateWalletCode(String codeWallet) {
        if (codeWallet == null || codeWallet.isBlank()) {
            throw new IllegalArgumentException(
                    "Le code du portefeuille est obligatoire."
            );
        }
    }

    public record NotificationResult(
            boolean published,
            int invoiceCount,
            BigDecimal totalAmount,
            String message
    ) {
    }
}