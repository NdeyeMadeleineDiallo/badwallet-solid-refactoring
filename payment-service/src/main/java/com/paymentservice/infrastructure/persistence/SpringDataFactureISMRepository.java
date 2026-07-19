package com.paymentservice.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paymentservice.domain.model.FactureISM;

interface SpringDataFactureISMRepository
        extends JpaRepository<FactureISM, String> {

    List<FactureISM> findByCodeWalletAndMoisAndPayee(
            String codeWallet,
            String mois,
            boolean payee
    );

    List<FactureISM>
    findByCodeWalletAndDateLimitePaiementBetweenAndPayee(
            String codeWallet,
            LocalDate startDate,
            LocalDate endDate,
            boolean payee
    );

    List<FactureISM> findByCodeWalletAndPayee(
            String codeWallet,
            boolean payee
    );
}