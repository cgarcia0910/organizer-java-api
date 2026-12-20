package com.example.api.calculationscenarios.repository;

import com.example.api.calculationscenarios.entity.CalculationScenarioRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CalculationScenarioRuleRepository extends JpaRepository<CalculationScenarioRule, UUID> {

    List<CalculationScenarioRule> findAllByTenantIdAndScenarioId(UUID tenantId, UUID scenarioId);

    Optional<CalculationScenarioRule> findByIdAndTenantIdAndScenarioId(UUID id, UUID tenantId, UUID scenarioId);
}
