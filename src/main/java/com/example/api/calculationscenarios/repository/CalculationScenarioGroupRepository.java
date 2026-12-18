package com.example.api.calculationscenarios.repository;

import com.example.api.calculationscenarios.entity.CalculationScenarioGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CalculationScenarioGroupRepository extends JpaRepository<CalculationScenarioGroup, UUID> {
    List<CalculationScenarioGroup> findAllByTenantIdAndScenarioId(UUID tenantId, UUID scenarioId);
}
