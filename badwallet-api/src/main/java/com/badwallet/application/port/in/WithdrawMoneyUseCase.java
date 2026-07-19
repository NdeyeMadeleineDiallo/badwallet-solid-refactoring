package com.badwallet.application.port.in;

import com.badwallet.application.command.WithdrawMoneyCommand;
import com.badwallet.domain.model.Wallet;

public interface WithdrawMoneyUseCase {

    Wallet withdraw(WithdrawMoneyCommand command);
}