package com.badwallet.infrastructure.adapter.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.badwallet.application.port.out.TransactionAuditPort;

@Component
public class MongoTransactionAuditAdapter
        implements TransactionAuditPort {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MongoTransactionAuditAdapter.class
            );

    private final SpringDataTransactionLogRepository repository;

    public MongoTransactionAuditAdapter(
            SpringDataTransactionLogRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public void logTransaction(
            Long walletId,
            String type,
            String amount,
            String status,
            String rawApiResponse,
            String reference
    ) {
        TransactionLogDocument document =
                new TransactionLogDocument(
                        walletId,
                        type,
                        amount,
                        status,
                        rawApiResponse,
                        reference
                );

        try {
            repository.save(document);
        } catch (Exception exception) {
            /*
             * Un échec MongoDB ne doit pas annuler
             * la transaction financière PostgreSQL.
             */
            log.error(
                    "Impossible d'enregistrer l'audit MongoDB "
                            + "du wallet {} : {}",
                    walletId,
                    exception.getMessage()
            );
        }
    }
}