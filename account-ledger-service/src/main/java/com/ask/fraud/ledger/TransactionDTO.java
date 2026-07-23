package com.ask.ledger;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionDTO(
        String transactionId,
        String userId,
        BigDecimal amount,
        String cardNumber,
        String merchantId,
        Instant timestamp) {
}

