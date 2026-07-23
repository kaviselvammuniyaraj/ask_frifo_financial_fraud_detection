package com.ask.ledger;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "ledger_entries")
public class LedgerEntry {

    @Id
    private String id;

    @Indexed(unique = true)
    private String transactionId;

    private String userId;
    private BigDecimal amount;
    private String merchantId;
    private Instant processedAt;

    public LedgerEntry() {
    }

    public LedgerEntry(String transactionId, String userId, BigDecimal amount, String merchantId, Instant processedAt) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.amount = amount;
        this.merchantId = merchantId;
        this.processedAt = processedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }
}

