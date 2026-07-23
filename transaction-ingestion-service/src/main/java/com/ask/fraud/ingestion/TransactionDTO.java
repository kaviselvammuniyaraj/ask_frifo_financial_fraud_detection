package com.ask.ingestion;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionDTO(
        @NotBlank(message = "transactionId is required")
        String transactionId,

        @NotBlank(message = "userId is required")
        String userId,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "amount must be greater than 0")
        BigDecimal amount,

        @NotBlank(message = "cardNumber is required")
        @Size(min = 12, max = 19, message = "cardNumber must be between 12 and 19 digits")
        String cardNumber,

        @NotBlank(message = "merchantId is required")
        String merchantId,

        @NotNull(message = "timestamp is required")
        @PastOrPresent(message = "timestamp must be in the past or present")
        Instant timestamp
) {
}

