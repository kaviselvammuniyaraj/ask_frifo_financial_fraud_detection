package com.ask.engine;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionEvent(
        String transactionId,
        String userId,
        BigDecimal amount,
        String cardNumber,
        String merchantId,
        Instant timestamp
) {
}

