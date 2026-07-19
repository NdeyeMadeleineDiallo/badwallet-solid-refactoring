package com.paymentservice.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.paymentservice.application.port.out.FactureRepository;
import com.paymentservice.domain.model.FactureISM;

@Component
public class JpaFactureISMAdapter
        implements FactureRepository<FactureISM> {

    private final SpringDataFactureISMRepository repository;

    public JpaFactureISMAdapter(
            SpringDataFactureISMRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public Optional<FactureISM> findByReference(
            String reference
    ) {
        return repository.findById(reference);
    }

    @Override
    public List<FactureISM> findAllByReferences(
            List<String> references
    ) {
        return repository.findAllById(references);
    }

    @Override
    public List<FactureISM> findByWalletAndMonthAndPaid(
            String codeWallet,
            String month,
            boolean paid
    ) {
        return repository.findByCodeWalletAndMoisAndPayee(
                codeWallet,
                month,
                paid
        );
    }

    @Override
    public List<FactureISM> findByWalletAndPeriodAndPaid(
            String codeWallet,
            LocalDate startDate,
            LocalDate endDate,
            boolean paid
    ) {
        return repository
                .findByCodeWalletAndDateLimitePaiementBetweenAndPayee(
                        codeWallet,
                        startDate,
                        endDate,
                        paid
                );
    }

    @Override
    public List<FactureISM> findByWalletAndPaid(
            String codeWallet,
            boolean paid
    ) {
        return repository.findByCodeWalletAndPayee(
                codeWallet,
                paid
        );
    }

    @Override
    public List<FactureISM> saveAll(
            List<FactureISM> factures
    ) {
        return repository.saveAll(factures);
    }
}