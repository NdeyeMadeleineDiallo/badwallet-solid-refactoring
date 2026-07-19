package com.badwallet.application.port.in;

import java.math.BigDecimal;

import com.badwallet.application.query.BalanceQuery;

public interface GetBalanceUseCase {

    BigDecimal getBalance(BalanceQuery query);
}