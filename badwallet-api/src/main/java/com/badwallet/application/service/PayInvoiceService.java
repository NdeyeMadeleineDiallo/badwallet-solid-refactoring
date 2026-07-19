package com.badwallet.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.badwallet.application.command.PayInvoiceCommand;
import com.badwallet.application.port.in.GetBalanceUseCase;
import com.badwallet.application.port.in.PayInvoiceUseCase;
import com.badwallet.application.port.out.ExternalPaymentPort;
import com.badwallet.application.port.out.WalletEventStorePort;
import com.badwallet.application.port.out.WalletPersistencePort;
import com.badwallet.application.query.BalanceQuery;
import com.badwallet.application.strategy.ExternalPaymentResult;
import com.badwallet.domain.enums.WalletEventType;
import com.badwallet.domain.event.TransactionCompletedEvent;
import com.badwallet.domain.exception.ExternalPaymentException;
import com.badwallet.domain.exception.InsufficientBalanceException;
import com.badwallet.domain.exception.WalletNotFoundException;
import com.badwallet.domain.model.Wallet;
import com.badwallet.domain.model.WalletEvent;

@Service
public class PayInvoiceService
        implements PayInvoiceUseCase {

    private final WalletPersistencePort walletPersistencePort;
    private final WalletEventStorePort walletEventStorePort;
    private final GetBalanceUseCase getBalanceUseCase;
    private final ExternalPaymentPort externalPaymentPort;
    private final TransactionEventPublisher transactionEventPublisher;

    public PayInvoiceService(
            WalletPersistencePort walletPersistencePort,
            WalletEventStorePort walletEventStorePort,
            GetBalanceUseCase getBalanceUseCase,
            TransactionEventPublisher transactionEventPublisher,
            ExternalPaymentPort externalPaymentPort
    ) {
        this.walletPersistencePort = walletPersistencePort;
        this.walletEventStorePort = walletEventStorePort;
        this.getBalanceUseCase = getBalanceUseCase;
        this.transactionEventPublisher = transactionEventPublisher;
        this.externalPaymentPort = externalPaymentPort;
    }

    @Override
    @Transactional
    public Wallet payInvoice(PayInvoiceCommand command) {
        Wallet wallet = walletPersistencePort
                .findByOwnerPhoneNumber(command.phoneNumber())
                .orElseThrow(
                        () -> new WalletNotFoundException(
                                command.phoneNumber()
                        )
                );

        BigDecimal currentBalance =
                getBalanceUseCase.getBalance(
                        BalanceQuery.cached(wallet.getId())
                );

        if (currentBalance.compareTo(command.amount()) < 0) {
            saveFailedEvent(
                    wallet,
                    command,
                    "Paiement refusé : solde insuffisant"
            );

            throw new InsufficientBalanceException(
                    currentBalance,
                    command.amount()
            );
        }

        ExternalPaymentResult result =
                processExternalPayment(command);

        String reference = resolveReference(
                command.externalReference(),
                result.reference()
        );

        WalletEvent successEvent = WalletEvent.success(
                wallet.getId(),
                WalletEventType.PAYMENT_COMPLETED,
                command.amount(),
                BigDecimal.ZERO,
                "Paiement facture "
                        + command.serviceName()
                        + " - Référence : "
                        + reference
        );

        walletEventStorePort.save(successEvent);

        BigDecimal newBalance =
                getBalanceUseCase.getBalance(
                        BalanceQuery.force(wallet.getId())
                );

        wallet.updateBalance(newBalance);

        Wallet savedWallet =
                walletPersistencePort.save(wallet);

        transactionEventPublisher.publish(
        new TransactionCompletedEvent(
                wallet.getId(),
                wallet.getOwner().getPhoneNumber(),
                "PAYMENT",
                command.amount(),
                reference,
                result.rawResponse()
        )
);

        return savedWallet;
    }

    private ExternalPaymentResult processExternalPayment(
            PayInvoiceCommand command
    ) {
        if (command.externalReference() != null
                && !command.externalReference().isBlank()) {
            return ExternalPaymentResult.success(
                    command.externalReference(),
                    """
                    {
                      "status": "SUCCESS",
                      "paymentReference": "%s"
                    }
                    """.formatted(command.externalReference())
            );
        }

        try {
            ExternalPaymentResult result =
                    externalPaymentPort.pay(
                            command.serviceName(),
                            command.phoneNumber(),
                            command.amount()
                    );

            if (!result.successful()) {
                throw new ExternalPaymentException(
                        result.message()
                );
            }

            return result;

        } catch (ExternalPaymentException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ExternalPaymentException(
                    "Échec de la communication avec le service de paiement.",
                    exception
            );
        }
    }

    private void saveFailedEvent(
            Wallet wallet,
            PayInvoiceCommand command,
            String reason
    ) {
        WalletEvent failedEvent = WalletEvent.failure(
                wallet.getId(),
                WalletEventType.PAYMENT_COMPLETED,
                command.amount(),
                BigDecimal.ZERO,
                "Paiement facture "
                        + command.serviceName()
                        + " échoué : "
                        + reason
        );

        walletEventStorePort.save(failedEvent);
    }

    private String resolveReference(
            String requestedReference,
            String returnedReference
    ) {
        if (requestedReference != null
                && !requestedReference.isBlank()) {
            return requestedReference;
        }

        if (returnedReference == null
                || returnedReference.isBlank()) {
            throw new ExternalPaymentException(
                    "Le service de paiement n'a retourné aucune référence."
            );
        }

        return returnedReference;
    }
}