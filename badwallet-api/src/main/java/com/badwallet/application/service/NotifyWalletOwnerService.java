package com.badwallet.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.badwallet.application.port.in.NotifyWalletOwnerUseCase;
import com.badwallet.application.port.out.SmsSenderPort;
import com.badwallet.application.port.out.WalletPersistencePort;
import com.badwallet.domain.exception.WalletNotFoundException;
import com.badwallet.domain.model.Wallet;

@Service
public class NotifyWalletOwnerService
        implements NotifyWalletOwnerUseCase {

    private final WalletPersistencePort walletPersistencePort;
    private final SmsSenderPort smsSenderPort;

    public NotifyWalletOwnerService(
            WalletPersistencePort walletPersistencePort,
            SmsSenderPort smsSenderPort
    ) {
        this.walletPersistencePort = walletPersistencePort;
        this.smsSenderPort = smsSenderPort;
    }

    @Override
    @Transactional(readOnly = true)
    public void notifyOwner(
            String codeWallet,
            String message
    ) {
        validateInput(codeWallet, message);

        Wallet wallet = walletPersistencePort
                .findByCode(codeWallet)
                .orElseThrow(
                        () -> new WalletNotFoundException(
                                "Code : " + codeWallet
                        )
                );

        if (wallet.getOwner() == null) {
            throw new IllegalStateException(
                    "Le portefeuille "
                            + codeWallet
                            + " ne possède aucun propriétaire."
            );
        }

        String phoneNumber =
                wallet.getOwner().getPhoneNumber();

        smsSenderPort.sendSms(
                phoneNumber,
                message
        );
    }

    private void validateInput(
            String codeWallet,
            String message
    ) {
        if (codeWallet == null || codeWallet.isBlank()) {
            throw new IllegalArgumentException(
                    "Le code du portefeuille est obligatoire."
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Le message de notification est obligatoire."
            );
        }
    }
}