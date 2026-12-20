package com.example.api.calculationscenarios.service;

import com.example.api.calculationscenarios.entity.CalculationRule;
import com.example.api.calculationscenarios.entity.CalculationRuleParam;
import com.example.api.calculationscenarios.mapper.CalculationScenarioMapper;
import com.example.api.calculationscenarios.repository.CalculationRuleParamRepository;
import com.example.api.calculationscenarios.repository.CalculationRuleRepository;
import com.example.dto.calculationscenarios.Rule;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CalculationRuleService {

    private final CalculationRuleRepository ruleRepository;
    private final CalculationRuleParamRepository paramRepository;
    private final CalculationScenarioMapper mapper;

    public CalculationRuleService(CalculationRuleRepository ruleRepository,
                                  CalculationRuleParamRepository paramRepository,
                                  CalculationScenarioMapper mapper) {
        this.ruleRepository = ruleRepository;
        this.paramRepository = paramRepository;
        this.mapper = mapper;
    }

    public List<Rule> listRules() {
        List<CalculationRule> rules = ruleRepository.findAll();
        if (rules.isEmpty()) {
            return List.of();
        }

        Set<UUID> ruleIds = rules.stream().map(CalculationRule::getId).collect(Collectors.toSet());
        Map<UUID, List<CalculationRuleParam>> paramsByRule = paramRepository.findAllByRuleIdIn(ruleIds)
                .stream()
                .collect(Collectors.groupingBy(CalculationRuleParam::getRuleId));

        return rules.stream()
                .map(rule -> mapper.toRule(rule, paramsByRule.getOrDefault(rule.getId(), List.of())))
                .toList();
    }
}
