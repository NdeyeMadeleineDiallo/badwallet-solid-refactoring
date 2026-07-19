package com.paymentservice.presentation.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record LookupFacturesRequest(
        @NotEmpty(message = "Les références sont obligatoires.")
        List<String> references,

        @NotBlank(message = "Le service est obligatoire.")
        String serviceName,

        Boolean allowPaid
) {

    public boolean paidInvoicesAllowed() {
        return Boolean.TRUE.equals(allowPaid);
    }
}