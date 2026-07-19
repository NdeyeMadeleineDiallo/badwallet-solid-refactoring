package com.paymentservice.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.paymentservice.application.port.out.FactureRepository;
import com.paymentservice.domain.model.Facture;

public abstract class FactureService<T extends Facture> {

    private final FactureRepository<T> factureRepository;

    protected FactureService(
            FactureRepository<T> factureRepository
    ) {
        this.factureRepository = factureRepository;
    }

    public BigDecimal calculateTotal(
            List<String> references,
            boolean allowPaid
    ) {
        validateReferences(references);

        List<T> factures =
                factureRepository.findAllByReferences(references);

        ensureAllFacturesExist(references, factures);

        BigDecimal total = BigDecimal.ZERO;

        for (T facture : factures) {
            if (facture.isPayee() && !allowPaid) {
                throw new IllegalStateException(
                        "Facture déjà payée : "
                                + facture.getReference()
                );
            }

            total = total.add(facture.getMontant());
        }

        return total;
    }

    public BigDecimal payFactures(
            String codeWallet,
            List<String> references
    ) {
        validateWalletCode(codeWallet);
        validateReferences(references);

        List<T> factures =
                factureRepository.findAllByReferences(references);

        ensureAllFacturesExist(references, factures);

        BigDecimal total = BigDecimal.ZERO;

        for (T facture : factures) {
            facture.verifierAppartenance(codeWallet);
            facture.marquerCommePayee();
            total = total.add(facture.getMontant());
        }

        factureRepository.saveAll(factures);

        return total;
    }

    public List<T> findCurrentUnpaid(
            String codeWallet,
            String currentMonth
    ) {
        validateWalletCode(codeWallet);

        return factureRepository.findByWalletAndMonthAndPaid(
                codeWallet,
                currentMonth,
                false
        );
    }

    public List<T> findUnpaidByPeriod(
            String codeWallet,
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateWalletCode(codeWallet);

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Les dates de début et de fin sont obligatoires."
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "La date de début doit précéder la date de fin."
            );
        }

        return factureRepository.findByWalletAndPeriodAndPaid(
                codeWallet,
                startDate,
                endDate,
                false
        );
    }

    public List<T> findAllUnpaid(String codeWallet) {
        validateWalletCode(codeWallet);

        return factureRepository.findByWalletAndPaid(
                codeWallet,
                false
        );
    }

    private void ensureAllFacturesExist(
            List<String> references,
            List<T> factures
    ) {
        Set<String> foundReferences = new HashSet<>();

        for (T facture : factures) {
            foundReferences.add(facture.getReference());
        }

        for (String reference : references) {
            if (!foundReferences.contains(reference)) {
                throw new IllegalArgumentException(
                        "Facture introuvable : " + reference
                );
            }
        }
    }

    private void validateReferences(List<String> references) {
        if (references == null || references.isEmpty()) {
            throw new IllegalArgumentException(
                    "Les références des factures sont obligatoires."
            );
        }
    }

    private void validateWalletCode(String codeWallet) {
        if (codeWallet == null || codeWallet.isBlank()) {
            throw new IllegalArgumentException(
                    "Le code du portefeuille est obligatoire."
            );
        }
    }
}