package de.graube.finanzplanabschluss;

import de.graube.finanzplanabschluss.model.CalculationModel;
import de.graube.finanzplanabschluss.repository.CalculationModelRepository;
import de.graube.finanzplanabschluss.services.CalculationService;
import de.graube.finanzplanabschluss.transferobjects.CalculationExecutionRequest;
import de.graube.finanzplanabschluss.transferobjects.CalculationRunResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class CalculationServiceIntegrationTest {

    @Autowired
    private CalculationService calculationService;

    @Autowired
    private CalculationModelRepository modelRepository;

    @Test
    void executesSampleModelSuccessfully() {
        CalculationModel model = modelRepository.findByCodeAndTenantId("foerdermittel-demo", "default").orElseThrow();

        CalculationRunResponse response = calculationService.execute(
                model.getId(),
                1,
                new CalculationExecutionRequest(
                        "default",
                        "DEFAULT",
                        Map.of(
                                "GESAMTAUSGABEN", new BigDecimal("1000"),
                                "FOERDERMITTEL", new BigDecimal("300"),
                                "KOFINANZIERUNG", new BigDecimal("100")
                        )));

        assertNotNull(response.runId());
        assertEquals("SUCCESS", response.status());
        assertEquals(3, response.results().size());
        assertEquals(0, response.results().stream().filter(r -> r.variableCode().equals("EIGENMITTEL")).findFirst().orElseThrow().numericValue().compareTo(new BigDecimal("600")));
        assertEquals(0, response.results().stream().filter(r -> r.variableCode().equals("FOERDERQUOTE")).findFirst().orElseThrow().numericValue().compareTo(new BigDecimal("0.3")));
        assertEquals(0, response.results().stream().filter(r -> r.variableCode().equals("RESTFINANZIERUNG")).findFirst().orElseThrow().numericValue().compareTo(new BigDecimal("100")));

        CalculationRunResponse storedRun = calculationService.getRun(response.runId());
        assertEquals("SUCCESS", storedRun.status());
        assertEquals(3, storedRun.results().size());
    }
}

