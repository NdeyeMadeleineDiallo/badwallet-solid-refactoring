package com.paymentservice.presentation.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.paymentservice.application.factory.FactureServiceFactory;
import com.paymentservice.application.service.InvoiceService;
import com.paymentservice.application.service.NotifyUnpaidInvoicesService;
import com.paymentservice.domain.model.Facture;
import com.paymentservice.presentation.request.LookupFacturesRequest;
import com.paymentservice.presentation.request.PayFacturesRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/external/factures")
public class FactureController {

    private final FactureServiceFactory factureServiceFactory;
    private final NotifyUnpaidInvoicesService notifyUnpaidInvoicesService;

    public FactureController(
        FactureServiceFactory factureServiceFactory,
        NotifyUnpaidInvoicesService notifyUnpaidInvoicesService
) {
    this.factureServiceFactory = factureServiceFactory;
    this.notifyUnpaidInvoicesService =
            notifyUnpaidInvoicesService;
}

    @PostMapping("/lookup")
    public ResponseEntity<Map<String, Object>> lookupFactures(
            @Valid @RequestBody LookupFacturesRequest request
    ) {
        InvoiceService service =
                factureServiceFactory.getService(
                        request.serviceName()
                );

        BigDecimal totalAmount = service.calculateTotal(
                request.references(),
                request.paidInvoicesAllowed()
        );

        return ResponseEntity.ok(
                Map.of(
                        "status", "SUCCESS",
                        "totalAmount", totalAmount
                )
        );
    }

    @PostMapping("/pay")
    public ResponseEntity<Map<String, Object>> payFactures(
            @Valid @RequestBody PayFacturesRequest request
    ) {
        InvoiceService service =
                factureServiceFactory.getService(
                        request.serviceName()
                );

        BigDecimal totalAmount = service.payFactures(
                request.codeWallet(),
                request.references()
        );

        String reference =
                "EXT-REF-" + java.util.UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "SUCCESS");
        response.put(
                "message",
                "Paiement de factures de "
                        + totalAmount
                        + " XOF réussi."
        );
        response.put("paymentReference", reference);
        response.put("totalAmount", totalAmount);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{codeWallet}/current")
    public ResponseEntity<Map<String, Object>> getCurrentFactures(
            @PathVariable String codeWallet,
            @RequestParam(required = false) String unite
    ) {
        String currentMonth = LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM")
        );

        Map<String, Object> response = new LinkedHashMap<>();

        if (unite != null && !unite.isBlank()) {
            InvoiceService service =
                    factureServiceFactory.getService(unite);

            response.put(
                    service.getType().name().toLowerCase(),
                    service.findCurrentUnpaid(
                            codeWallet,
                            currentMonth
                    )
            );

            return ResponseEntity.ok(response);
        }

        for (String type : List.of("ISM", "WOYAFAL")) {
            InvoiceService service =
                    factureServiceFactory.getService(type);

            response.put(
                    type.toLowerCase(),
                    service.findCurrentUnpaid(
                            codeWallet,
                            currentMonth
                    )
            );
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{codeWallet}/periode")
    public ResponseEntity<Map<String, Object>> getFacturesByPeriod(
            @PathVariable String codeWallet,
            @RequestParam String debut,
            @RequestParam String fin
    ) {
        LocalDate startDate = LocalDate.parse(debut);
        LocalDate endDate = LocalDate.parse(fin);

        Map<String, Object> response = new LinkedHashMap<>();

        for (String type : List.of("ISM", "WOYAFAL")) {
            InvoiceService service =
                    factureServiceFactory.getService(type);

            List<? extends Facture> factures =
                    service.findUnpaidByPeriod(
                            codeWallet,
                            startDate,
                            endDate
                    );

            response.put(type.toLowerCase(), factures);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{codeWallet}/notify")
public ResponseEntity<Map<String, Object>> notifyUnpaidFactures(
        @PathVariable String codeWallet
) {
    NotifyUnpaidInvoicesService.NotificationResult result =
            notifyUnpaidInvoicesService.notifyWallet(codeWallet);

    Map<String, Object> response = new LinkedHashMap<>();

    response.put("status", "SUCCESS");
    response.put("published", result.published());
    response.put("invoiceCount", result.invoiceCount());
    response.put("totalAmount", result.totalAmount());
    response.put("message", result.message());

    return ResponseEntity.ok(response);
}
}