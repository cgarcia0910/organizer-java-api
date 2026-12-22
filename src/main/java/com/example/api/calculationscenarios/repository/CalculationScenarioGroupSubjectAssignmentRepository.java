package com.example.api.calculationscenarios.repository;

import com.example.api.calculationscenarios.entity.CalculationScenarioGroupSubjectAssignment;
import com.example.api.calculationscenarios.entity.CalculationScenarioGroupSubjectAssignmentId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface CalculationScenarioGroupSubjectAssignmentRepository
        extends JpaRepository<CalculationScenarioGroupSubjectAssignment, CalculationScenarioGroupSubjectAssignmentId> {

    List<CalculationScenarioGroupSubjectAssignment> findAllByTenantIdAndIdGroupIdIn(UUID tenantId, Collection<UUID> groupIds);
}
