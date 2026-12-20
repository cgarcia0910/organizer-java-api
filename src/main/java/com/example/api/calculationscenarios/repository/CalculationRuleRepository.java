package com.example.api.calculationscenarios.repository;

import com.example.api.calculationscenarios.entity.CalculationRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CalculationRuleRepository extends JpaRepository<CalculationRule, UUID> {
}
