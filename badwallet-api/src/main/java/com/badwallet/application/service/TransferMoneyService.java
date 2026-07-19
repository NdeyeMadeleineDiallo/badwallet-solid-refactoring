package com.badwallet.application.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.badwallet.application.command.TransferMoneyCommand;
import com.badwallet.application.port.in.GetBalanceUseCase;
import com.badwallet.application.port.in.TransferMoneyUseCase;
import com.badwallet.application.port.out.WalletEventStorePort;
import com.badwallet.application.port.out.WalletPersistencePort;
import com.badwallet.application.query.BalanceQuery;
import com.badwallet.domain.enums.WalletEventType;
import com.badwallet.domain.event.TransactionCompletedEvent;
import com.badwallet.domain.exception.InsufficientBalanceException;
import com.badwallet.domain.exception.WalletNotFoundException;
import com.badwallet.domain.model.Wallet;
import com.badwallet.domain.model.WalletEvent;

@Service
public class TransferMoneyService
        implements TransferMoneyUseCase {

    private final WalletPersistencePort walletPersistencePort;
    private final WalletEventStorePort walletEventStorePort;
    private final GetBalanceUseCase getBalanceUseCase;
    private final TransactionEventPublisher transactionEventPublisher;

    public TransferMoneyService(
            WalletPersistencePort walletPersistencePort,
            WalletEventStorePort walletEventStorePort,
            TransactionEventPublisher transactionEventPublisher,
            GetBalanceUseCase getBalanceUseCase
    ) {
        this.walletPersistencePort = walletPersistencePort;
        this.walletEventStorePort = walletEventStorePort;
        this.getBalanceUseCase = getBalanceUseCase;
        this.transactionEventPublisher = transactionEventPublisher;
    }

    @Override
    @Transactional
    public Wallet transfer(TransferMoneyCommand command) {
        Wallet senderWallet = walletPersistencePort
                .findByOwnerPhoneNumber(command.senderPhone())
                .orElseThrow(
                        () -> new WalletNotFoundException(
                                command.senderPhone()
                        )
                );

        Wallet receiverWallet = walletPersistencePort
                .findByOwnerPhoneNumber(command.receiverPhone())
                .orElseThrow(
                        () -> new WalletNotFoundException(
                                command.receiverPhone()
                        )
                );

        BigDecimal senderBalance =
                getBalanceUseCase.getBalance(
                        BalanceQuery.cached(senderWallet.getId())
                );

        if (senderBalance.compareTo(command.amount()) < 0) {
            saveFailedEvent(senderWallet, command);

            throw new InsufficientBalanceException(
                    senderBalance,
                    command.amount()
            );
        }

        saveSuccessfulEvents(
                senderWallet,
                receiverWallet,
                command
        );

        BigDecimal newSenderBalance =
                getBalanceUseCase.getBalance(
                        BalanceQuery.force(senderWallet.getId())
                );

        BigDecimal newReceiverBalance =
                getBalanceUseCase.getBalance(
                        BalanceQuery.force(receiverWallet.getId())
                );

        senderWallet.updateBalance(newSenderBalance);
        receiverWallet.updateBalance(newReceiverBalance);

        Wallet savedSenderWallet =
                walletPersistencePort.save(senderWallet);

        walletPersistencePort.save(receiverWallet);

        String reference =
                resolveReference(command.externalReference());

        transactionEventPublisher.publish(
        new TransactionCompletedEvent(
                senderWallet.getId(),
                senderWallet.getOwner().getPhoneNumber(),
                "TRANSFER_SENT",
                command.amount(),
                reference,
                buildAuditResponse(
                        command.receiverPhone(),
                        newSenderBalance,
                        newReceiverBalance
                )
        )
);

transactionEventPublisher.publish(
        new TransactionCompletedEvent(
                receiverWallet.getId(),
                receiverWallet.getOwner().getPhoneNumber(),
                "TRANSFER_RECEIVED",
                command.amount(),
                null,
                null
        )
);

        return savedSenderWallet;
    }

    private void saveSuccessfulEvents(
            Wallet senderWallet,
            Wallet receiverWallet,
            TransferMoneyCommand command
    ) {
        WalletEvent senderEvent = WalletEvent.success(
                senderWallet.getId(),
                WalletEventType.TRANSFER_SENT,
                command.amount(),
                BigDecimal.ZERO,
                "Transfert vers " + command.receiverPhone()
        );

        WalletEvent receiverEvent = WalletEvent.success(
                receiverWallet.getId(),
                WalletEventType.TRANSFER_RECEIVED,
                command.amount(),
                BigDecimal.ZERO,
                "Transfert reçu de " + command.senderPhone()
        );

        walletEventStorePort.save(senderEvent);
        walletEventStorePort.save(receiverEvent);
    }

    private void saveFailedEvent(
            Wallet senderWallet,
            TransferMoneyCommand command
    ) {
        WalletEvent failedEvent = WalletEvent.failure(
                senderWallet.getId(),
                WalletEventType.TRANSFER_SENT,
                command.amount(),
                BigDecimal.ZERO,
                "Transfert vers "
                        + command.receiverPhone()
                        + " échoué : solde insuffisant"
        );

        walletEventStorePort.save(failedEvent);
    }

    private String resolveReference(
            String externalReference
    ) {
        if (externalReference != null
                && !externalReference.isBlank()) {
            return externalReference;
        }

        return "TX-"
                + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    private String buildAuditResponse(
            String receiverPhone,
            BigDecimal senderBalance,
            BigDecimal receiverBalance
    ) {
        return """
                {
                  "receiverPhone": "%s",
                  "senderBalance": %s,
                  "receiverBalance": %s
                }
                """.formatted(
                receiverPhone,
                senderBalance.toPlainString(),
                receiverBalance.toPlainString()
        );
    }
}