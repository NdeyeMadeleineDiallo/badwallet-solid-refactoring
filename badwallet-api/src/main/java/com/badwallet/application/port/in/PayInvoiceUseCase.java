package com.badwallet.application.port.in;

import com.badwallet.application.command.PayInvoiceCommand;
import com.badwallet.domain.model.Wallet;

public interface PayInvoiceUseCase {

    Wallet payInvoice(PayInvoiceCommand command);
}