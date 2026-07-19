package com.badwallet.domain.policy;

import java.math.BigDecimal;

public interface WithdrawalFeePolicy {

    BigDecimal calculate(BigDecimal amount);
}