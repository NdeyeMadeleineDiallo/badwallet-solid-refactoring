package com.badwallet.infrastructure.adapter.audit;

import org.springframework.data.mongodb.repository.MongoRepository;

interface SpringDataTransactionLogRepository
        extends MongoRepository<TransactionLogDocument, String> {
}