package com.example.api.calculationscenarios.repository;

import com.example.api.calculationscenarios.entity.CalculationScenario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CalculationScenarioRepository extends JpaRepository<CalculationScenario, UUID>, JpaSpecificationExecutor<CalculationScenario> {
    List<CalculationScenario> findAllByTenantId(UUID tenantId);

    Optional<CalculationScenario> findByIdAndTenantId(UUID id, UUID tenantId);
}
