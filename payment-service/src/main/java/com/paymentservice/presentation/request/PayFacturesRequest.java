package com.paymentservice.presentation.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record PayFacturesRequest(
        @NotBlank(message = "Le code du portefeuille est obligatoire.")
        String codeWallet,

        @NotEmpty(message = "Les références sont obligatoires.")
        List<String> references,

        @NotBlank(message = "Le service est obligatoire.")
        String serviceName
) {
}