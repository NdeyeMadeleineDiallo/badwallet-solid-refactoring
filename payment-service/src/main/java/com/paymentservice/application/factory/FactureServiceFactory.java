package com.paymentservice.application.factory;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.paymentservice.application.service.InvoiceService;
import com.paymentservice.domain.enums.FactureType;


@Component
public class FactureServiceFactory {

    private final Map<FactureType, InvoiceService> services;

    public FactureServiceFactory(
            List<InvoiceService> invoiceServices
    ) {
        this.services = new EnumMap<>(FactureType.class);

        for (InvoiceService service : invoiceServices) {
            InvoiceService previous = services.put(
                    service.getType(),
                    service
            );

            if (previous != null) {
                throw new IllegalStateException(
                        "Plusieurs services sont configurés pour "
                                + service.getType()
                );
            }
        }
    }

    public InvoiceService getService(String type) {
        FactureType factureType = FactureType.from(type);
        return getService(factureType);
    }

    public InvoiceService getService(FactureType type) {
        InvoiceService service = services.get(type);

        if (service == null) {
            throw new IllegalArgumentException(
                    "Aucun service de facture disponible pour : "
                            + type
            );
        }

        return service;
    }

    public Collection<InvoiceService> getAllServices() {
    return List.copyOf(services.values());
}
}