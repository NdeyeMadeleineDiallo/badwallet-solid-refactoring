package com.badwallet.application.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.badwallet.application.command.WithdrawMoneyCommand;
import com.badwallet.application.port.in.GetBalanceUseCase;
import com.badwallet.application.port.in.WithdrawMoneyUseCase;
import com.badwallet.application.port.out.WalletEventStorePort;
import com.badwallet.application.port.out.WalletPersistencePort;
import com.badwallet.application.query.BalanceQuery;
import com.badwallet.domain.enums.WalletEventType;
import com.badwallet.domain.event.TransactionCompletedEvent;
import com.badwallet.domain.exception.InsufficientBalanceException;
import com.badwallet.domain.exception.WalletNotFoundException;
import com.badwallet.domain.model.Wallet;
import com.badwallet.domain.model.WalletEvent;
import com.badwallet.domain.policy.WithdrawalFeePolicy;

@Service
public class WithdrawMoneyService
        implements WithdrawMoneyUseCase {

    private final WalletPersistencePort walletPersistencePort;
    private final WalletEventStorePort walletEventStorePort;
    private final GetBalanceUseCase getBalanceUseCase;
    private final WithdrawalFeePolicy withdrawalFeePolicy;
    private final TransactionEventPublisher transactionEventPublisher;

    public WithdrawMoneyService(
            WalletPersistencePort walletPersistencePort,
            WalletEventStorePort walletEventStorePort,
            GetBalanceUseCase getBalanceUseCase,
            TransactionEventPublisher transactionEventPublisher,
            WithdrawalFeePolicy withdrawalFeePolicy
    ) {
        this.walletPersistencePort = walletPersistencePort;
        this.walletEventStorePort = walletEventStorePort;
        this.getBalanceUseCase = getBalanceUseCase;
        this.transactionEventPublisher = transactionEventPublisher;
        this.withdrawalFeePolicy = withdrawalFeePolicy;
    }

    @Override
    @Transactional
    public Wallet withdraw(WithdrawMoneyCommand command) {
        Wallet wallet = walletPersistencePort
                .findByOwnerPhoneNumber(command.phoneNumber())
                .orElseThrow(
                        () -> new WalletNotFoundException(
                                command.phoneNumber()
                        )
                );

        BigDecimal fees =
                withdrawalFeePolicy.calculate(command.amount());

        BigDecimal totalDebit =
                command.amount().add(fees);

        BigDecimal currentBalance =
                getBalanceUseCase.getBalance(
                        BalanceQuery.cached(wallet.getId())
                );

        if (currentBalance.compareTo(totalDebit) < 0) {
            saveFailedEvent(
                    wallet,
                    command.amount(),
                    fees
            );

            throw new InsufficientBalanceException(
                    currentBalance,
                    totalDebit
            );
        }

        WalletEvent successEvent = WalletEvent.success(
                wallet.getId(),
                WalletEventType.MONEY_WITHDRAWN,
                command.amount(),
                fees,
                "Retrait d'argent"
        );

        walletEventStorePort.save(successEvent);

        BigDecimal newBalance =
                getBalanceUseCase.getBalance(
                        BalanceQuery.force(wallet.getId())
                );

        wallet.updateBalance(newBalance);

        Wallet savedWallet =
                walletPersistencePort.save(wallet);

        String reference =
                resolveReference(command.externalReference());

        transactionEventPublisher.publish(
        new TransactionCompletedEvent(
                wallet.getId(),
                wallet.getOwner().getPhoneNumber(),
                "WITHDRAW",
                command.amount(),
                reference,
                buildAuditResponse(fees, totalDebit)
        )
);

        return savedWallet;
    }

    private void saveFailedEvent(
            Wallet wallet,
            BigDecimal amount,
            BigDecimal fees
    ) {
        WalletEvent failedEvent = WalletEvent.failure(
                wallet.getId(),
                WalletEventType.MONEY_WITHDRAWN,
                amount,
                fees,
                "Retrait refusé : solde insuffisant"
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

        return "WD-"
                + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    private String buildAuditResponse(
            BigDecimal fees,
            BigDecimal totalDebit
    ) {
        return """
                {
                  "fees": %s,
                  "totalDebit": %s
                }
                """.formatted(
                fees.toPlainString(),
                totalDebit.toPlainString()
        );
    }
}