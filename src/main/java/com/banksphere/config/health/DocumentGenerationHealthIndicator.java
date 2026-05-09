package com.banksphere.config.health;

import com.banksphere.service.PdfGeneratorService;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class DocumentGenerationHealthIndicator implements HealthIndicator {

    private final PdfGeneratorService pdfGeneratorService;

    public DocumentGenerationHealthIndicator(PdfGeneratorService pdfGeneratorService) {
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @Override
    public Health health() {
        try {
            // Test rapide de génération PDF (simulation légère)
            boolean canGenerate = pdfGeneratorService.testPdfGeneration();

            if (canGenerate) {
                return Health.up()
                        .withDetail("service", "Document Generation (OpenPDF)")
                        .withDetail("status", "OPERATIONAL")
                        .withDetail("message", "Génération de PDF fonctionnelle")
                        .withDetail("storage", "Disque local OK")
                        .build();
            } else {
                return Health.outOfService()
                        .withDetail("service", "Document Generation")
                        .withDetail("status", "DEGRADED")
                        .withDetail("message", "Problème lors du test de génération PDF")
                        .build();
            }
        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("service", "Document Generation (OpenPDF)")
                    .withDetail("status", "DOWN")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}