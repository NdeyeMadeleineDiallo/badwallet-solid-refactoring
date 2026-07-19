package com.paymentservice.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paymentservice.domain.model.FactureWOYAFAL;

interface SpringDataFactureWOYAFALRepository
        extends JpaRepository<FactureWOYAFAL, String> {

    List<FactureWOYAFAL> findByCodeWalletAndMoisAndPayee(
            String codeWallet,
            String mois,
            boolean payee
    );

    List<FactureWOYAFAL>
    findByCodeWalletAndDateLimitePaiementBetweenAndPayee(
            String codeWallet,
            LocalDate startDate,
            LocalDate endDate,
            boolean payee
    );

    List<FactureWOYAFAL> findByCodeWalletAndPayee(
            String codeWallet,
            boolean payee
    );
}