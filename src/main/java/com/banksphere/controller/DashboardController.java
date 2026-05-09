package com.banksphere.controller;

import com.banksphere.dto.response.DashboardDto;
import com.banksphere.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Récupère le tableau de bord du client connecté
     * (inclut statistiques client + statistiques globales ADMIN)
     */
    @GetMapping
    @PreAuthorize("hasRole('CLIENT') or hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<DashboardDto> getDashboard() {
        DashboardDto dashboard = dashboardService.getDashboard();
        return ResponseEntity.ok(dashboard);
    }
}