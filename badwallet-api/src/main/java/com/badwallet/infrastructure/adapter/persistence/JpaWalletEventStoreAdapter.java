package com.badwallet.infrastructure.adapter.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import com.badwallet.application.port.out.WalletEventStorePort;
import com.badwallet.domain.model.WalletEvent;

@Component
public class JpaWalletEventStoreAdapter
        implements WalletEventStorePort {

    private final SpringDataWalletEventRepository repository;

    public JpaWalletEventStoreAdapter(
            SpringDataWalletEventRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public WalletEvent save(WalletEvent event) {
        return repository.save(event);
    }

    @Override
    public List<WalletEvent> findByWalletId(Long walletId) {
        return repository
                .findByWalletIdOrderByCreatedAtAscIdAsc(walletId);
    }
}