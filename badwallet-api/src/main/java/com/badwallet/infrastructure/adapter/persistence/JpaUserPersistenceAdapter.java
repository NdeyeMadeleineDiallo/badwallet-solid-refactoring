package com.badwallet.infrastructure.adapter.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.badwallet.application.port.out.UserPersistencePort;
import com.badwallet.domain.model.User;

@Component
public class JpaUserPersistenceAdapter
        implements UserPersistencePort {

    private final SpringDataUserRepository repository;

    public JpaUserPersistenceAdapter(
            SpringDataUserRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        return repository.save(user);
    }

    @Override
    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<User> findByPhoneNumber(
            String phoneNumber
    ) {
        return repository.findByPhoneNumber(phoneNumber);
    }

    @Override
    public boolean existsByPhoneNumber(
            String phoneNumber
    ) {
        return repository.existsByPhoneNumber(phoneNumber);
    }
}