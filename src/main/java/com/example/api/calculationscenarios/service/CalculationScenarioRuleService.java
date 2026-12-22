package com.example.api.calculationscenarios.service;

import com.example.api.auth.TenantContext;
import com.example.api.calculationscenarios.entity.CalculationRule;
import com.example.api.calculationscenarios.entity.CalculationRuleParam;
import com.example.api.calculationscenarios.entity.CalculationScenario;
import com.example.api.calculationscenarios.entity.CalculationScenarioRule;
import com.example.api.calculationscenarios.entity.CalculationScenarioRuleParam;
import com.example.api.calculationscenarios.mapper.CalculationScenarioMapper;
import com.example.api.calculationscenarios.repository.CalculationRuleParamRepository;
import com.example.api.calculationscenarios.repository.CalculationRuleRepository;
import com.example.api.calculationscenarios.repository.CalculationScenarioRepository;
import com.example.api.calculationscenarios.repository.CalculationScenarioRuleParamRepository;
import com.example.api.calculationscenarios.repository.CalculationScenarioRuleRepository;
import com.example.api.catalog.exception.BadRequestException;
import com.example.api.catalog.exception.ResourceNotFoundException;
import com.example.dto.calculationscenarios.CreateScenarioRuleRequest;
import com.example.dto.calculationscenarios.ScenarioRule;
import com.example.dto.calculationscenarios.ScenarioRuleParamValue;
import com.example.dto.calculationscenarios.UpdateScenarioRuleParamValue;
import com.example.dto.calculationscenarios.UpdateScenarioRuleParamsRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CalculationScenarioRuleService {

    private final CalculationScenarioRepository scenarioRepository;
    private final CalculationRuleRepository ruleRepository;
    private final CalculationRuleParamRepository ruleParamRepository;
    private final CalculationScenarioRuleRepository scenarioRuleRepository;
    private final CalculationScenarioRuleParamRepository scenarioRuleParamRepository;
    private final CalculationScenarioMapper mapper;

    // Local instance: the application context does not expose an ObjectMapper bean.
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public CalculationScenarioRuleService(CalculationScenarioRepository scenarioRepository,
                                          CalculationRuleRepository ruleRepository,
                                          CalculationRuleParamRepository ruleParamRepository,
                                          CalculationScenarioRuleRepository scenarioRuleRepository,
                                          CalculationScenarioRuleParamRepository scenarioRuleParamRepository,
                                          CalculationScenarioMapper mapper) {
        this.scenarioRepository = scenarioRepository;
        this.ruleRepository = ruleRepository;
        this.ruleParamRepository = ruleParamRepository;
        this.scenarioRuleRepository = scenarioRuleRepository;
        this.scenarioRuleParamRepository = scenarioRuleParamRepository;
        this.mapper = mapper;
    }

    public List<ScenarioRule> listScenarioRules(UUID scenarioId) {
        UUID tenantId = TenantContext.getTenantId();
        findScenarioInTenant(scenarioId, tenantId);

        List<CalculationScenarioRule> scenarioRules =
                scenarioRuleRepository.findAllByTenantIdAndScenarioId(tenantId, scenarioId);
        if (scenarioRules.isEmpty()) {
            return List.of();
        }

        Set<UUID> ruleIds = scenarioRules.stream().map(CalculationScenarioRule::getRuleId).collect(Collectors.toSet());
        Map<UUID, CalculationRule> rulesById = ruleRepository.findAllById(ruleIds)
                .stream()
                .collect(Collectors.toMap(CalculationRule::getId, r -> r));
        Map<UUID, List<CalculationRuleParam>> paramsByRule = ruleParamRepository.findAllByRuleIdIn(ruleIds)
                .stream()
                .collect(Collectors.groupingBy(CalculationRuleParam::getRuleId));

        Set<UUID> scenarioRuleIds = scenarioRules.stream().map(CalculationScenarioRule::getId).collect(Collectors.toSet());
        Map<UUID, Map<UUID, JsonNode>> valuesByScenarioRule = new HashMap<>();
        for (CalculationScenarioRuleParam value
                : scenarioRuleParamRepository.findAllByTenantIdAndScenarioRuleIdIn(tenantId, scenarioRuleIds)) {
            valuesByScenarioRule
                    .computeIfAbsent(value.getScenarioRuleId(), k -> new HashMap<>())
                    .put(value.getParamId(), value.getValue());
        }

        List<ScenarioRule> result = new ArrayList<>();
        for (CalculationScenarioRule scenarioRule : scenarioRules) {
            CalculationRule rule = rulesById.get(scenarioRule.getRuleId());
            result.add(mapper.toScenarioRule(
                    scenarioRule,
                    rule,
                    paramsByRule.getOrDefault(rule.getId(), List.of()),
                    valuesByScenarioRule.getOrDefault(scenarioRule.getId(), Map.of())));
        }
        return result;
    }

    @Transactional
    public ScenarioRule createScenarioRule(UUID scenarioId, CreateScenarioRuleRequest request) {
        UUID tenantId = TenantContext.getTenantId();
        findScenarioInTenant(scenarioId, tenantId);

        UUID ruleId = Objects.requireNonNull(request.getRuleId(), "ruleId es obligatorio");
        CalculationRule rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Regla no encontrada"));
        List<CalculationRuleParam> params = ruleParamRepository.findAllByRuleIdIn(List.of(ruleId));
        Set<UUID> validParamIds = params.stream().map(CalculationRuleParam::getId).collect(Collectors.toSet());

        List<ScenarioRuleParamValue> requested = request.getParams() == null ? List.of() : request.getParams();
        Set<UUID> seen = new HashSet<>();
        for (ScenarioRuleParamValue item : requested) {
            if (!validParamIds.contains(item.getParamId())) {
                throw new BadRequestException("El parámetro no pertenece a la regla");
            }
            if (!seen.add(item.getParamId())) {
                throw new BadRequestException("Un parámetro no puede aparecer más de una vez");
            }
        }

        CalculationScenarioRule scenarioRule = scenarioRuleRepository.save(
                new CalculationScenarioRule(tenantId, scenarioId, ruleId));

        Map<UUID, JsonNode> values = new HashMap<>();
        for (ScenarioRuleParamValue item : requested) {
            JsonNode value = toJson(item.getValue());
            scenarioRuleParamRepository.save(new CalculationScenarioRuleParam(
                    tenantId, scenarioRule.getId(), ruleId, item.getParamId(), value));
            values.put(item.getParamId(), value);
        }

        return mapper.toScenarioRule(scenarioRule, rule, params, values);
    }

    @Transactional
    public List<ScenarioRule> updateScenarioRuleParams(UUID scenarioId, UpdateScenarioRuleParamsRequest request) {
        UUID tenantId = TenantContext.getTenantId();
        findScenarioInTenant(scenarioId, tenantId);

        List<UpdateScenarioRuleParamValue> items = request.getParams() == null ? List.of() : request.getParams();
        for (UpdateScenarioRuleParamValue item : items) {
            scenarioRuleRepository.findByIdAndTenantIdAndScenarioId(item.getScenarioRuleId(), tenantId, scenarioId)
                    .orElseThrow(() -> new ResourceNotFoundException("Regla del escenario no encontrada"));

            CalculationScenarioRuleParam value = scenarioRuleParamRepository
                    .findByTenantIdAndScenarioRuleIdAndParamId(tenantId, item.getScenarioRuleId(), item.getParamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parámetro no encontrado en la regla del escenario"));
            value.setValue(toJson(item.getValue()));
            scenarioRuleParamRepository.save(value);
        }

        return listScenarioRules(scenarioId);
    }

    private JsonNode toJson(Object value) {
        return value == null ? null : OBJECT_MAPPER.valueToTree(value);
    }

    private CalculationScenario findScenarioInTenant(UUID scenarioId, UUID tenantId) {
        return scenarioRepository.findByIdAndTenantId(scenarioId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Escenario no encontrado"));
    }
}
