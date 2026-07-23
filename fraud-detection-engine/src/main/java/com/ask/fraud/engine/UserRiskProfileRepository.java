package com.ask.engine;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRiskProfileRepository extends JpaRepository<UserRiskProfile, String> {
}

