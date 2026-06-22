package de.graube.finanzplanabschluss.controller;


import de.graube.finanzplanabschluss.transferobjects.CalculationRunResponse;
import de.graube.finanzplanabschluss.services.CalculationService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/runs")
@CrossOrigin(origins = "http://localhost:4200")
class CalculationRunController {

    private final CalculationService calculationService;

    CalculationRunController(CalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @GetMapping("/{runId}")
    CalculationRunResponse getRun(@PathVariable UUID runId) {
        return calculationService.getRun(runId);
    }
}

