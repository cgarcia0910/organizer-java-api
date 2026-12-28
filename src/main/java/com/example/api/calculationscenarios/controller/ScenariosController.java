package com.example.api.calculationscenarios.controller;

import com.example.api.calculationscenarios.ScenariosApi;
import com.example.api.calculationscenarios.service.CalculationScenarioService;
import com.example.api.calculationscenarios.service.ScenarioCalculationService;
import com.example.dto.calculationscenarios.CourseTimetable;
import com.example.dto.calculationscenarios.CreateScenarioRequest;
import com.example.dto.calculationscenarios.Scenario;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class ScenariosController implements ScenariosApi {

    private final CalculationScenarioService calculationScenarioService;

    private final ScenarioCalculationService scenarioCalculationService;

    public ScenariosController(CalculationScenarioService calculationScenarioService,
                               ScenarioCalculationService scenarioCalculationService) {
        this.scenarioCalculationService = scenarioCalculationService;
        this.calculationScenarioService = calculationScenarioService;
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR')")
    public ResponseEntity<Scenario> createScenario(CreateScenarioRequest createScenarioRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(calculationScenarioService.createScenario(createScenarioRequest));
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR','CATALOG_READER','TEACHER')")
    public ResponseEntity<List<Scenario>> getScenarios() {
        return ResponseEntity.ok(calculationScenarioService.listScenarios());
    }

    @Override
    @PreAuthorize("hasAnyRole('CATALOG_ADMIN','CATALOG_EDITOR','CATALOG_READER','TEACHER')")
    public ResponseEntity<List<CourseTimetable>> calculateScenario(UUID idScenario) {
        return ResponseEntity.ok(scenarioCalculationService.calculate(idScenario));
    }
}
