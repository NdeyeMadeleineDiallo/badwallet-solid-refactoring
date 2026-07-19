package com.paymentservice.application.service;

import org.springframework.stereotype.Service;

import com.paymentservice.application.port.out.FactureRepository;
import com.paymentservice.domain.enums.FactureType;
import com.paymentservice.domain.model.FactureWOYAFAL;

@Service
public class FactureWOYAFALService
        extends FactureService<FactureWOYAFAL>
        implements InvoiceService {

    public FactureWOYAFALService(
            FactureRepository<FactureWOYAFAL> factureRepository
    ) {
        super(factureRepository);
    }

    @Override
    public FactureType getType() {
        return FactureType.WOYAFAL;
    }
}