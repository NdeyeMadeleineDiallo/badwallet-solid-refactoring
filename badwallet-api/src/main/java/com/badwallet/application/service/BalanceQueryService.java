package com.badwallet.application.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.badwallet.application.port.in.GetBalanceUseCase;
import com.badwallet.application.port.out.BalanceCachePort;
import com.badwallet.application.port.out.WalletEventStorePort;
import com.badwallet.application.port.out.WalletPersistencePort;
import com.badwallet.application.query.BalanceQuery;
import com.badwallet.domain.enums.WalletEventType;
import com.badwallet.domain.exception.WalletNotFoundException;
import com.badwallet.domain.model.WalletEvent;

@Service
@Transactional(readOnly = true)
public class BalanceQueryService implements GetBalanceUseCase {

    private final WalletPersistencePort walletPersistencePort;
    private final WalletEventStorePort walletEventStorePort;
    private final BalanceCachePort balanceCachePort;

    public BalanceQueryService(
            WalletPersistencePort walletPersistencePort,
            WalletEventStorePort walletEventStorePort,
            BalanceCachePort balanceCachePort
    ) {
        this.walletPersistencePort = walletPersistencePort;
        this.walletEventStorePort = walletEventStorePort;
        this.balanceCachePort = balanceCachePort;
    }

    @Override
    public BigDecimal getBalance(BalanceQuery query) {
        ensureWalletExists(query.walletId());

        if (!query.forceRecalculate()) {
            Optional<BigDecimal> cachedBalance =
                    balanceCachePort.getBalance(query.walletId());

            if (cachedBalance.isPresent()) {
                return cachedBalance.get();
            }
        }

        List<WalletEvent> events =
                walletEventStorePort.findByWalletId(query.walletId());

        BigDecimal computedBalance = replay(events);

        balanceCachePort.saveBalance(
                query.walletId(),
                computedBalance
        );

        return computedBalance;
    }

    private void ensureWalletExists(Long walletId) {
        if (walletPersistencePort.findById(walletId).isEmpty()) {
            throw new WalletNotFoundException(walletId);
        }
    }

    private BigDecimal replay(List<WalletEvent> events) {
        BigDecimal balance = BigDecimal.ZERO;

        for (WalletEvent event : events) {
            if (!event.isSuccessful()) {
                continue;
            }

            balance = applyEvent(balance, event);
        }

        return balance;
    }

    private BigDecimal applyEvent(
            BigDecimal currentBalance,
            WalletEvent event
    ) {
        WalletEventType eventType = event.getEventType();

        return switch (eventType) {
            case WALLET_CREATED,
                 MONEY_DEPOSITED,
                 TRANSFER_RECEIVED ->
                    currentBalance.add(event.getAmount());

            case MONEY_WITHDRAWN ->
                    currentBalance.subtract(
                            event.getAmount().add(event.getFees())
                    );

            case TRANSFER_SENT,
                 PAYMENT_COMPLETED ->
                    currentBalance.subtract(event.getAmount());
        };
    }
}