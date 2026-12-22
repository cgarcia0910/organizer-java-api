package com.example.api.calculationscenarios.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "calculation_scenario_rules_params")
public class CalculationScenarioRuleParam {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "calculation_scenario_rules_id", nullable = false)
    private UUID scenarioRuleId;

    @Column(name = "rule_id", nullable = false)
    private UUID ruleId;

    @Column(name = "param_id", nullable = false)
    private UUID paramId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "value", columnDefinition = "jsonb")
    private JsonNode value;

    public CalculationScenarioRuleParam(UUID tenantId, UUID scenarioRuleId, UUID ruleId, UUID paramId, JsonNode value) {
        this.tenantId = tenantId;
        this.scenarioRuleId = scenarioRuleId;
        this.ruleId = ruleId;
        this.paramId = paramId;
        this.value = value;
    }
}
