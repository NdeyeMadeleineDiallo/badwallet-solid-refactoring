package com.badwallet.infrastructure.adapter.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.badwallet.domain.model.Wallet;

interface SpringDataWalletRepository
        extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByCode(String code);

    Optional<Wallet> findByOwnerPhoneNumber(String phoneNumber);

    boolean existsByCode(String code);

    boolean existsByOwnerPhoneNumber(String phoneNumber);
}