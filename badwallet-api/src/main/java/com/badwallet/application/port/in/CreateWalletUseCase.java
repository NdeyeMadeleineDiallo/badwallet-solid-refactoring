package com.badwallet.application.port.in;

import com.badwallet.application.command.CreateWalletCommand;
import com.badwallet.domain.model.Wallet;

public interface CreateWalletUseCase {

    Wallet createWallet(CreateWalletCommand command);
}