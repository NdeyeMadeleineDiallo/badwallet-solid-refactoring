package com.badwallet.infrastructure.adapter.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.badwallet.domain.model.WalletEvent;

interface SpringDataWalletEventRepository
        extends JpaRepository<WalletEvent, Long> {

    List<WalletEvent>
    findByWalletIdOrderByCreatedAtAscIdAsc(Long walletId);
}