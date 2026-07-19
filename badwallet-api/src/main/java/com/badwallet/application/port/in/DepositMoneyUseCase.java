package com.badwallet.application.port.in;

import com.badwallet.application.command.DepositMoneyCommand;
import com.badwallet.domain.model.Wallet;

public interface DepositMoneyUseCase {

    Wallet deposit(DepositMoneyCommand command);
}