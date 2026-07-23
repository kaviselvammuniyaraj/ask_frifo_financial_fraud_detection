package com.ask.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FraudEvaluationFunctionTest {

    @Mock
    private UserRiskProfileRepository userRiskProfileRepository;

    @InjectMocks
    private FraudEvaluationFunction fraudEvaluationFunction;

    @Test
    void shouldRouteHighValueTransactionToFraudAlerts() {
        UserRiskProfile profile = new UserRiskProfile("user-001", BigDecimal.valueOf(1000), BigDecimal.ZERO, false);
        when(userRiskProfileRepository.findById("user-001")).thenReturn(Optional.of(profile));

        TransactionEvent event = new TransactionEvent(
                "tx-001",
                "user-001",
                BigDecimal.valueOf(5000),
                "4111111111111111",
                "merchant-001",
                java.time.Instant.now());

        TransactionDecision decision = fraudEvaluationFunction.evaluate(event);

        assertThat(decision.destinationTopic()).isEqualTo("fraud-alerts");
        assertThat(decision.status()).isEqualTo("ALERT");
    }

    @Test
    void shouldApproveTransactionBelowDailyLimit() {
        UserRiskProfile profile = new UserRiskProfile("user-002", BigDecimal.valueOf(1000), BigDecimal.ZERO, false);
        when(userRiskProfileRepository.findById("user-002")).thenReturn(Optional.of(profile));

        TransactionEvent event = new TransactionEvent(
                "tx-002",
                "user-002",
                BigDecimal.valueOf(250),
                "4111111111111111",
                "merchant-002",
                java.time.Instant.now());

        TransactionDecision decision = fraudEvaluationFunction.evaluate(event);

        assertThat(decision.destinationTopic()).isEqualTo("approved-transactions");
        assertThat(decision.status()).isEqualTo("APPROVED");
    }

    @Test
    void shouldFlagTransactionWhenProfileIsBlocked() {
        UserRiskProfile profile = new UserRiskProfile("user-003", BigDecimal.valueOf(1000), BigDecimal.ZERO, true);
        when(userRiskProfileRepository.findById("user-003")).thenReturn(Optional.of(profile));

        TransactionEvent event = new TransactionEvent(
                "tx-003",
                "user-003",
                BigDecimal.valueOf(100),
                "4111111111111111",
                "merchant-003",
                java.time.Instant.now());

        TransactionDecision decision = fraudEvaluationFunction.evaluate(event);

        assertThat(decision.destinationTopic()).isEqualTo("fraud-alerts");
        assertThat(decision.status()).isEqualTo("ALERT");
    }

    @Test
    void shouldUseDefaultProfileWhenUserProfileMissing() {
        when(userRiskProfileRepository.findById("missing-user")).thenReturn(Optional.empty());

        TransactionEvent event = new TransactionEvent(
                "tx-004",
                "missing-user",
                BigDecimal.valueOf(100),
                "4111111111111111",
                "merchant-004",
                java.time.Instant.now());

        TransactionDecision decision = fraudEvaluationFunction.evaluate(event);

        assertThat(decision.destinationTopic()).isEqualTo("approved-transactions");
        assertThat(decision.status()).isEqualTo("APPROVED");
    }
}

