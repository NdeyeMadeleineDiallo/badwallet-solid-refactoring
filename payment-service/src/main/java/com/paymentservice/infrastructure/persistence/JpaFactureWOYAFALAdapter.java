package com.paymentservice.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.paymentservice.application.port.out.FactureRepository;
import com.paymentservice.domain.model.FactureWOYAFAL;

@Component
public class JpaFactureWOYAFALAdapter
        implements FactureRepository<FactureWOYAFAL> {

    private final SpringDataFactureWOYAFALRepository repository;

    public JpaFactureWOYAFALAdapter(
            SpringDataFactureWOYAFALRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public Optional<FactureWOYAFAL> findByReference(
            String reference
    ) {
        return repository.findById(reference);
    }

    @Override
    public List<FactureWOYAFAL> findAllByReferences(
            List<String> references
    ) {
        return repository.findAllById(references);
    }

    @Override
    public List<FactureWOYAFAL> findByWalletAndMonthAndPaid(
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
    public List<FactureWOYAFAL> findByWalletAndPeriodAndPaid(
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
    public List<FactureWOYAFAL> findByWalletAndPaid(
            String codeWallet,
            boolean paid
    ) {
        return repository.findByCodeWalletAndPayee(
                codeWallet,
                paid
        );
    }

    @Override
    public List<FactureWOYAFAL> saveAll(
            List<FactureWOYAFAL> factures
    ) {
        return repository.saveAll(factures);
    }
}