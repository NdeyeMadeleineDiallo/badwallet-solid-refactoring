package com.badwallet.application.port.in;

import java.util.List;

import com.badwallet.domain.model.WalletEvent;

public interface GetWalletHistoryUseCase {

    List<WalletEvent> getHistory(String phoneNumber);
}