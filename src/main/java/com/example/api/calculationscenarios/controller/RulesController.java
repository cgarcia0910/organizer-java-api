package com.example.api.calculationscenarios.controller;

import com.example.api.calculationscenarios.RulesApi;
import com.example.api.calculationscenarios.service.CalculationRuleService;
import com.example.dto.calculationscenarios.Rule;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RulesController implements RulesApi {

    private final CalculationRuleService calculationRuleService;

    public RulesController(CalculationRuleService calculationRuleService) {
        this.calculationRuleService = calculationRuleService;
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR','CATALOG_READER','TEACHER')")
    public ResponseEntity<List<Rule>> getRules() {
        return ResponseEntity.ok(calculationRuleService.listRules());
    }
}
