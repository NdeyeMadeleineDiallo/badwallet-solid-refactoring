package com.paymentservice.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.paymentservice.domain.enums.FactureType;
import com.paymentservice.domain.model.Facture;

public interface InvoiceService {

    FactureType getType();

    BigDecimal calculateTotal(
            List<String> references,
            boolean allowPaid
    );

    BigDecimal payFactures(
            String codeWallet,
            List<String> references
    );

    List<? extends Facture> findCurrentUnpaid(
            String codeWallet,
            String currentMonth
    );

    List<? extends Facture> findUnpaidByPeriod(
            String codeWallet,
            LocalDate startDate,
            LocalDate endDate
    );

    List<? extends Facture> findAllUnpaid(
            String codeWallet
    );
}