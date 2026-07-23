package com.ask.ledger;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface LedgerEntryRepository extends MongoRepository<LedgerEntry, String> {
    Optional<LedgerEntry> findByTransactionId(String transactionId);
}

