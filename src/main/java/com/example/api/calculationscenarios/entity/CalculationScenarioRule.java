package com.example.api.calculationscenarios.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "calculation_scenario_rules")
public class CalculationScenarioRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "scenario_id", nullable = false)
    private UUID scenarioId;

    @Column(name = "rule_id", nullable = false)
    private UUID ruleId;

    public CalculationScenarioRule(UUID tenantId, UUID scenarioId, UUID ruleId) {
        this.tenantId = tenantId;
        this.scenarioId = scenarioId;
        this.ruleId = ruleId;
    }
}
