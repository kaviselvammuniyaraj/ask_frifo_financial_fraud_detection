package com.ask.engine;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.function.Function;

@Component
public class FraudEvaluationFunction {

    private final UserRiskProfileRepository userRiskProfileRepository;

    public FraudEvaluationFunction(UserRiskProfileRepository userRiskProfileRepository) {
        this.userRiskProfileRepository = userRiskProfileRepository;
    }

    @Bean
    public Function<TransactionEvent, TransactionDecision> evaluateTransaction() {
        return this::evaluate;
    }

    public TransactionDecision evaluate(TransactionEvent transaction) {
        UserRiskProfile profile = getUserRiskProfile(transaction.userId());

        boolean isFraud = profile.isBlocked()
                || transaction.amount().compareTo(profile.getDailySpendingLimit()) > 0;

        return new TransactionDecision(
                transaction.transactionId(),
                transaction.userId(),
                transaction.amount(),
                isFraud ? "fraud-alerts" : "approved-transactions",
                isFraud ? "ALERT" : "APPROVED");
    }

    @Cacheable(cacheNames = "userRiskProfiles", key = "#userId")
    public UserRiskProfile getUserRiskProfile(String userId) {
        String safeUserId = userId == null ? "" : userId;
        return userRiskProfileRepository.findById(safeUserId)
                .orElseGet(() -> new UserRiskProfile(safeUserId, BigDecimal.valueOf(1000), BigDecimal.ZERO, false));
    }
}

