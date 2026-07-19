package com.badwallet.infrastructure.adapter.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.badwallet.application.port.out.WalletPersistencePort;
import com.badwallet.domain.model.Wallet;

@Component
public class JpaWalletPersistenceAdapter
        implements WalletPersistencePort {

    private final SpringDataWalletRepository repository;

    public JpaWalletPersistenceAdapter(
            SpringDataWalletRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public Wallet save(Wallet wallet) {
        return repository.save(wallet);
    }

    @Override
    public Optional<Wallet> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Wallet> findByCode(String code) {
        return repository.findByCode(code);
    }

    @Override
    public Optional<Wallet> findByOwnerPhoneNumber(
            String phoneNumber
    ) {
        return repository.findByOwnerPhoneNumber(phoneNumber);
    }

    @Override
    public boolean existsByCode(String code) {
        return repository.existsByCode(code);
    }

    @Override
    public boolean existsByOwnerPhoneNumber(
            String phoneNumber
    ) {
        return repository.existsByOwnerPhoneNumber(phoneNumber);
    }
}