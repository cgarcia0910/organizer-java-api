package com.example.api.calculationscenarios.repository;

import com.example.api.calculationscenarios.entity.CalculationScenarioRuleParam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CalculationScenarioRuleParamRepository extends JpaRepository<CalculationScenarioRuleParam, UUID> {

    List<CalculationScenarioRuleParam> findAllByTenantIdAndScenarioRuleIdIn(UUID tenantId, Collection<UUID> scenarioRuleIds);

    Optional<CalculationScenarioRuleParam> findByTenantIdAndScenarioRuleIdAndParamId(UUID tenantId, UUID scenarioRuleId, UUID paramId);
}
