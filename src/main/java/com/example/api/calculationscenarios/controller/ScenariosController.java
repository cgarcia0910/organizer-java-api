package com.example.api.calculationscenarios.controller;

import com.example.api.calculationscenarios.ScenariosApi;
import com.example.api.calculationscenarios.service.CalculationScenarioService;
import com.example.dto.calculationscenarios.CreateScenarioRequest;
import com.example.dto.calculationscenarios.Scenario;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ScenariosController implements ScenariosApi {

    private final CalculationScenarioService calculationScenarioService;

    public ScenariosController(CalculationScenarioService calculationScenarioService) {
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
}
