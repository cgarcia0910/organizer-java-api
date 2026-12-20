package com.example.api.calculationscenarios.controller;

import com.example.api.calculationscenarios.ScenarioRulesApi;
import com.example.api.calculationscenarios.service.CalculationScenarioRuleService;
import com.example.dto.calculationscenarios.CreateScenarioRuleRequest;
import com.example.dto.calculationscenarios.ScenarioRule;
import com.example.dto.calculationscenarios.UpdateScenarioRuleParamsRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class ScenarioRulesController implements ScenarioRulesApi {

    private final CalculationScenarioRuleService calculationScenarioRuleService;

    public ScenarioRulesController(CalculationScenarioRuleService calculationScenarioRuleService) {
        this.calculationScenarioRuleService = calculationScenarioRuleService;
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR','CATALOG_READER','TEACHER')")
    public ResponseEntity<List<ScenarioRule>> getScenarioRules(UUID idScenario) {
        return ResponseEntity.ok(calculationScenarioRuleService.listScenarioRules(idScenario));
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR')")
    public ResponseEntity<ScenarioRule> createScenarioRule(UUID idScenario,
                                                           CreateScenarioRuleRequest createScenarioRuleRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(calculationScenarioRuleService.createScenarioRule(idScenario, createScenarioRuleRequest));
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR')")
    public ResponseEntity<List<ScenarioRule>> updateScenarioRuleParams(UUID idScenario,
                                                                       UpdateScenarioRuleParamsRequest updateScenarioRuleParamsRequest) {
        return ResponseEntity.ok(calculationScenarioRuleService.updateScenarioRuleParams(idScenario, updateScenarioRuleParamsRequest));
    }
}
