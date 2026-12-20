package com.example.api.calculationscenarios.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "calculation_rules")
public class CalculationRule {

    @Id
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "rule_type", nullable = false)
    private String ruleType;

    @Column(name = "rule_entity", nullable = false)
    private String ruleEntity;
}
