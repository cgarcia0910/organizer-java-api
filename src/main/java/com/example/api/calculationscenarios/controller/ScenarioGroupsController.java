package com.example.api.calculationscenarios.controller;

import com.example.api.calculationscenarios.ScenarioGroupsApi;
import com.example.api.calculationscenarios.service.CalculationScenarioService;
import com.example.dto.calculationscenarios.CreateScenarioGroupRequest;
import com.example.dto.calculationscenarios.ScenarioGroup;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class ScenarioGroupsController implements ScenarioGroupsApi {

    private final CalculationScenarioService calculationScenarioService;

    public ScenarioGroupsController(CalculationScenarioService calculationScenarioService) {
        this.calculationScenarioService = calculationScenarioService;
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR')")
    public ResponseEntity<ScenarioGroup> createScenarioGroup(UUID idScenario,
                                                             CreateScenarioGroupRequest createScenarioGroupRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(calculationScenarioService.createScenarioGroup(idScenario, createScenarioGroupRequest));
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR','CATALOG_READER','TEACHER')")
    public ResponseEntity<List<ScenarioGroup>> getScenarioGroups(UUID idScenario) {
        return ResponseEntity.ok(calculationScenarioService.listScenarioGroups(idScenario));
    }
}
