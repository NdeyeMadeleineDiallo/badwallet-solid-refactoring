package com.paymentservice.application.service;

import org.springframework.stereotype.Service;

import com.paymentservice.application.port.out.FactureRepository;
import com.paymentservice.domain.enums.FactureType;
import com.paymentservice.domain.model.FactureISM;

@Service
public class FactureISMService
        extends FactureService<FactureISM>
        implements InvoiceService {

    public FactureISMService(
            FactureRepository<FactureISM> factureRepository
    ) {
        super(factureRepository);
    }

    @Override
    public FactureType getType() {
        return FactureType.ISM;
    }
}