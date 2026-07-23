package com.ask.engine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "user_risk_profiles")
public class UserRiskProfile {

    @Id
    @Column(name = "user_id", nullable = false, unique = true)
    private String userId;

    @Column(name = "daily_spending_limit", nullable = false)
    private BigDecimal dailySpendingLimit;

    @Column(name = "risk_score", nullable = false)
    private BigDecimal riskScore;

    @Column(name = "is_blocked", nullable = false)
    private boolean isBlocked;

    public UserRiskProfile() {
    }

    public UserRiskProfile(String userId, BigDecimal dailySpendingLimit, BigDecimal riskScore, boolean isBlocked) {
        this.userId = userId;
        this.dailySpendingLimit = dailySpendingLimit;
        this.riskScore = riskScore;
        this.isBlocked = isBlocked;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public BigDecimal getDailySpendingLimit() {
        return dailySpendingLimit;
    }

    public void setDailySpendingLimit(BigDecimal dailySpendingLimit) {
        this.dailySpendingLimit = dailySpendingLimit;
    }

    public BigDecimal getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(BigDecimal riskScore) {
        this.riskScore = riskScore;
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }
}

