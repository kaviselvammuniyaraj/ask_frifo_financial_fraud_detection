package com.ask.ledger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.function.Consumer;

@Configuration
public class LedgerConsumer {

    private static final Logger log = LoggerFactory.getLogger(LedgerConsumer.class);

    private final LedgerEntryRepository ledgerEntryRepository;

    public LedgerConsumer(LedgerEntryRepository ledgerEntryRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Bean
    public Consumer<TransactionDTO> processApprovedTransaction() {
        return transaction -> {
            if (transaction == null || transaction.transactionId() == null || transaction.transactionId().isBlank()) {
                log.warn("Received an invalid transaction event with no transactionId");
                return;
            }

            ledgerEntryRepository.findByTransactionId(transaction.transactionId())
                    .ifPresentOrElse(
                            existing -> log.info("Ledger entry already exists for transactionId={}",
                                    transaction.transactionId()),
                            () -> {
                                LedgerEntry entry = new LedgerEntry(
                                        transaction.transactionId(),
                                        transaction.userId(),
                                        transaction.amount(),
                                        transaction.merchantId(),
                                        Instant.now());
                                ledgerEntryRepository.save(entry);
                                log.info("Persisted ledger entry for transactionId={}", transaction.transactionId());
                            });
        };
    }
}

