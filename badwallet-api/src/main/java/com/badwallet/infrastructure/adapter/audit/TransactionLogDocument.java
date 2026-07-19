package com.badwallet.infrastructure.adapter.audit;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "transaction_logs")
public class TransactionLogDocument {

    @Id
    private String id;

    private Long walletId;
    private String type;
    private String amount;
    private String status;
    private String rawApiResponse;
    private String reference;
    private Instant createdAt;

    protected TransactionLogDocument() {
    }

    public TransactionLogDocument(
            Long walletId,
            String type,
            String amount,
            String status,
            String rawApiResponse,
            String reference
    ) {
        this.walletId = walletId;
        this.type = type;
        this.amount = amount;
        this.status = status;
        this.rawApiResponse = rawApiResponse;
        this.reference = reference;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public Long getWalletId() {
        return walletId;
    }

    public String getType() {
        return type;
    }

    public String getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getRawApiResponse() {
        return rawApiResponse;
    }

    public String getReference() {
        return reference;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}