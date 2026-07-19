package com.badwallet.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.badwallet.application.command.CreateWalletCommand;
import com.badwallet.application.port.in.CreateWalletUseCase;
import com.badwallet.application.port.out.UserPersistencePort;
import com.badwallet.application.port.out.WalletEventStorePort;
import com.badwallet.application.port.out.WalletPersistencePort;
import com.badwallet.domain.enums.WalletEventType;
import com.badwallet.domain.exception.DuplicatePhoneNumberException;
import com.badwallet.domain.exception.DuplicateWalletCodeException;
import com.badwallet.domain.model.User;
import com.badwallet.domain.model.Wallet;
import com.badwallet.domain.model.WalletEvent;

@Service
public class CreateWalletService implements CreateWalletUseCase {

    private final UserPersistencePort userPersistencePort;
    private final WalletPersistencePort walletPersistencePort;
    private final WalletEventStorePort walletEventStorePort;

    public CreateWalletService(
            UserPersistencePort userPersistencePort,
            WalletPersistencePort walletPersistencePort,
            WalletEventStorePort walletEventStorePort
    ) {
        this.userPersistencePort = userPersistencePort;
        this.walletPersistencePort = walletPersistencePort;
        this.walletEventStorePort = walletEventStorePort;
    }

    @Override
    @Transactional
    public Wallet createWallet(CreateWalletCommand command) {
        validateUniqueness(command);

        User user = User.create(
                command.email(),
                command.phoneNumber()
        );

        User savedUser = userPersistencePort.save(user);

        Wallet wallet = Wallet.create(
                savedUser,
                command.currency(),
                command.initialBalance(),
                command.code()
        );

        Wallet savedWallet = walletPersistencePort.save(wallet);

        WalletEvent creationEvent = WalletEvent.success(
                savedWallet.getId(),
                WalletEventType.WALLET_CREATED,
                command.initialBalance(),
                BigDecimal.ZERO,
                "Création du portefeuille " + savedWallet.getCode()
        );

        walletEventStorePort.save(creationEvent);

        return savedWallet;
    }

    private void validateUniqueness(
            CreateWalletCommand command
    ) {
        if (userPersistencePort.existsByPhoneNumber(
                command.phoneNumber()
        )) {
            throw new DuplicatePhoneNumberException(
                    command.phoneNumber()
            );
        }

        if (walletPersistencePort.existsByCode(
                command.code()
        )) {
            throw new DuplicateWalletCodeException(
                    command.code()
            );
        }
    }
}