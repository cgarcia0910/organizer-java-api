package com.example.api.calculationscenarios.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "calculation_scenario_groups_subject_assignment")
public class CalculationScenarioGroupSubjectAssignment {

    @EmbeddedId
    private CalculationScenarioGroupSubjectAssignmentId id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    public CalculationScenarioGroupSubjectAssignment(UUID tenantId, UUID groupId, UUID subjectId, UUID teacherId) {
        this.tenantId = tenantId;
        this.id = new CalculationScenarioGroupSubjectAssignmentId(groupId, subjectId, teacherId);
    }
}
