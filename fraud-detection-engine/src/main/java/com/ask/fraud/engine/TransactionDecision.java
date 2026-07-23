package com.ask.engine;

import java.math.BigDecimal;

public record TransactionDecision(
        String transactionId,
        String userId,
        BigDecimal amount,
        String destinationTopic,
        String status) {
}

