package com.badwallet.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.badwallet.application.command.DepositMoneyCommand;
import com.badwallet.application.factory.PaymentStrategyFactory;
import com.badwallet.application.port.in.DepositMoneyUseCase;
import com.badwallet.application.port.in.GetBalanceUseCase;
import com.badwallet.application.port.out.TransactionAuditPort;
import com.badwallet.application.port.out.WalletEventStorePort;
import com.badwallet.application.port.out.WalletPersistencePort;
import com.badwallet.application.query.BalanceQuery;
import com.badwallet.application.strategy.PaymentResult;
import com.badwallet.application.strategy.PaymentStrategy;
import com.badwallet.domain.enums.WalletEventType;
import com.badwallet.domain.event.TransactionCompletedEvent;
import com.badwallet.domain.exception.ExternalPaymentException;
import com.badwallet.domain.exception.WalletNotFoundException;
import com.badwallet.domain.model.Wallet;
import com.badwallet.domain.model.WalletEvent;

@Service
public class DepositMoneyService
        implements DepositMoneyUseCase {

    private final WalletPersistencePort walletPersistencePort;
    private final WalletEventStorePort walletEventStorePort;
    private final PaymentStrategyFactory paymentStrategyFactory;
    private final GetBalanceUseCase getBalanceUseCase;
    private final TransactionEventPublisher transactionEventPublisher;

    public DepositMoneyService(
            WalletPersistencePort walletPersistencePort,
            WalletEventStorePort walletEventStorePort,
            TransactionAuditPort transactionAuditPort,
            PaymentStrategyFactory paymentStrategyFactory,
            TransactionEventPublisher transactionEventPublisher,
            GetBalanceUseCase getBalanceUseCase
    ) {
        this.walletPersistencePort = walletPersistencePort;
        this.walletEventStorePort = walletEventStorePort;
        this.paymentStrategyFactory = paymentStrategyFactory;
        this.transactionEventPublisher = transactionEventPublisher;
        this.getBalanceUseCase = getBalanceUseCase;
    }

    @Override
    @Transactional
    public Wallet deposit(DepositMoneyCommand command) {
        Wallet wallet = walletPersistencePort
                .findById(command.walletId())
                .orElseThrow(
                        () -> new WalletNotFoundException(
                                command.walletId()
                        )
                );

        PaymentStrategy strategy =
                paymentStrategyFactory.getStrategy(
                        command.paymentMethod()
                );

        PaymentResult paymentResult;

        try {
            paymentResult = strategy.process(
                    command.amount(),
                    wallet.getCurrency(),
                    command.paymentToken()
            );
        } catch (Exception exception) {
            saveFailedEvent(
                    command,
                    "Échec du dépôt : " + exception.getMessage()
            );

            throw new ExternalPaymentException(
                    "Le dépôt externe a échoué.",
                    exception
            );
        }

        if (!paymentResult.successful()) {
            saveFailedEvent(
                    command,
                    paymentResult.message()
            );

            throw new ExternalPaymentException(
                    paymentResult.message()
            );
        }

        String reference = resolveReference(
                command,
                paymentResult
        );

        WalletEvent successEvent = WalletEvent.success(
                wallet.getId(),
                WalletEventType.MONEY_DEPOSITED,
                command.amount(),
                BigDecimal.ZERO,
                "Dépôt via "
                        + command.paymentMethod()
                        + " - Référence : "
                        + reference
        );

        walletEventStorePort.save(successEvent);

        BigDecimal newBalance = getBalanceUseCase.getBalance(
                BalanceQuery.force(wallet.getId())
        );

        wallet.updateBalance(newBalance);

        Wallet savedWallet =
                walletPersistencePort.save(wallet);

        transactionEventPublisher.publish(
        new TransactionCompletedEvent(
                wallet.getId(),
                wallet.getOwner().getPhoneNumber(),
                "DEPOSIT",
                command.amount(),
                reference,
                paymentResult.rawResponse()
        )
);


        return savedWallet;
    }

    private void saveFailedEvent(
            DepositMoneyCommand command,
            String reason
    ) {
        WalletEvent failedEvent = WalletEvent.failure(
                command.walletId(),
                WalletEventType.MONEY_DEPOSITED,
                command.amount(),
                BigDecimal.ZERO,
                reason
        );

        walletEventStorePort.save(failedEvent);
    }

    private String resolveReference(
            DepositMoneyCommand command,
            PaymentResult result
    ) {
        if (command.externalReference() != null
                && !command.externalReference().isBlank()) {
            return command.externalReference();
        }

        return result.reference();
    }
}