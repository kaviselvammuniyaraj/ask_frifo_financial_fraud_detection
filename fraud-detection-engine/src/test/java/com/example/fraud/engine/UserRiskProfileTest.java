package com.ask.engine;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class UserRiskProfileTest {

    @Test
    void shouldExposeMutatorsAndAccessors() {
        UserRiskProfile profile = new UserRiskProfile();

        profile.setUserId("user-001");
        profile.setDailySpendingLimit(BigDecimal.valueOf(2000));
        profile.setRiskScore(BigDecimal.valueOf(0.75));
        profile.setBlocked(true);

        assertThat(profile.getUserId()).isEqualTo("user-001");
        assertThat(profile.getDailySpendingLimit()).isEqualTo(BigDecimal.valueOf(2000));
        assertThat(profile.getRiskScore()).isEqualTo(BigDecimal.valueOf(0.75));
        assertThat(profile.isBlocked()).isTrue();
    }

    @Test
    void shouldInitializeValuesFromConstructor() {
        UserRiskProfile profile = new UserRiskProfile("user-002", BigDecimal.valueOf(1500), BigDecimal.ONE, false);

        assertThat(profile.getUserId()).isEqualTo("user-002");
        assertThat(profile.getDailySpendingLimit()).isEqualTo(BigDecimal.valueOf(1500));
        assertThat(profile.getRiskScore()).isEqualTo(BigDecimal.ONE);
        assertThat(profile.isBlocked()).isFalse();
    }
}

