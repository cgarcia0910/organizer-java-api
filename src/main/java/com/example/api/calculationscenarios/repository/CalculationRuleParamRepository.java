package com.example.api.calculationscenarios.repository;

import com.example.api.calculationscenarios.entity.CalculationRuleParam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface CalculationRuleParamRepository extends JpaRepository<CalculationRuleParam, UUID> {

    List<CalculationRuleParam> findAllByRuleIdIn(Collection<UUID> ruleIds);
}
