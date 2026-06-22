package de.graube.finanzplanabschluss.configuration;

import de.graube.finanzplanabschluss.model.ValueType;
import de.graube.finanzplanabschluss.model.VariableKind;
import de.graube.finanzplanabschluss.repository.CalculationModelRepository;
import de.graube.finanzplanabschluss.services.CalculationService;
import de.graube.finanzplanabschluss.services.DefaultFormulaEngine;
import de.graube.finanzplanabschluss.services.FormulaEngine;
import de.graube.finanzplanabschluss.transferobjects.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
class ApplicationConfiguration {

    @Bean
    FormulaEngine formulaEngine() {
        return new DefaultFormulaEngine();
    }

    @Bean
    CommandLineRunner sampleDataLoader(CalculationModelRepository modelRepository, CalculationService calculationService) {
        return args -> {
            if (modelRepository.count() > 0) {
                return;
            }

            calculationService.createModel(new CalculationModelRequest(
                    "foerdermittel-demo",
                    "Fördermittel-Kalkulation",
                    "Beispielmodell für Ausgaben, Förderquote und Restfinanzierung",
                    "default",
                    new ModelVersionRequest(
                            "Initiale Demo-Version",
                            List.of(new ScenarioRequest("DEFAULT", "Standard", "Standard-Szenario", true)),
                            List.of(
                                    new VariableRequest("GESAMTAUSGABEN", "Gesamtausgaben", VariableKind.INPUT, ValueType.DECIMAL, true, "Alle Kosten des Projekts"),
                                    new VariableRequest("FOERDERMITTEL", "Fördermittel", VariableKind.INPUT, ValueType.DECIMAL, true, "Zuschüsse und Förderungen"),
                                    new VariableRequest("KOFINANZIERUNG", "Kofinanzierung", VariableKind.INPUT, ValueType.DECIMAL, true, "Weitere Finanzierung"),
                                    new VariableRequest("EIGENMITTEL", "Eigenmittel", VariableKind.OUTPUT, ValueType.DECIMAL, true, "Vom Träger aufzubringender Anteil"),
                                    new VariableRequest("FOERDERQUOTE", "Förderquote", VariableKind.OUTPUT, ValueType.DECIMAL, true, "Fördermittelanteil an den Gesamtausgaben"),
                                    new VariableRequest("RESTFINANZIERUNG", "Restfinanzierung", VariableKind.OUTPUT, ValueType.DECIMAL, true, "Offener Finanzierungsbedarf")
                            ),
                            List.of(
                                    new FormulaRequest(null, "EIGENMITTEL", "GESAMTAUSGABEN - FOERDERMITTEL - KOFINANZIERUNG", 1, "Eigenmittel berechnen"),
                                    new FormulaRequest(null, "FOERDERQUOTE", "FOERDERMITTEL / GESAMTAUSGABEN", 2, "Förderquote berechnen"),
                                    new FormulaRequest(null, "RESTFINANZIERUNG", "GESAMTAUSGABEN - FOERDERMITTEL - EIGENMITTEL", 3, "Restfinanzierung berechnen")
                            )
                    )));
        };
    }
}

