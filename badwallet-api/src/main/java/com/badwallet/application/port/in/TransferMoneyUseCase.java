package com.badwallet.application.port.in;

import com.badwallet.application.command.TransferMoneyCommand;
import com.badwallet.domain.model.Wallet;

public interface TransferMoneyUseCase {

    Wallet transfer(TransferMoneyCommand command);
}