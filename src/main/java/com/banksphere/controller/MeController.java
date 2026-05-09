package com.banksphere.controller;

import com.banksphere.dto.response.AccountDto;
import com.banksphere.dto.response.BeneficiaryDto;
import com.banksphere.dto.response.DashboardDto;
import com.banksphere.dto.response.UserDto;
import com.banksphere.service.AccountService;
import com.banksphere.service.BeneficiaryService;
import com.banksphere.service.DashboardService;
import com.banksphere.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final AccountService accountService;
    private final BeneficiaryService beneficiaryService;
    private final DashboardService dashboardService;
    private final UserService userService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<DashboardDto> getCurrentUserDashboard() {
        return ResponseEntity.ok(dashboardService.getDashboard());
    }

    @GetMapping("/accounts")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Page<AccountDto>> getMyAccounts(Pageable pageable) {
        return ResponseEntity.ok(accountService.getMyAccounts(pageable));
    }

    @GetMapping("/beneficiaries")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Page<BeneficiaryDto>> getMyBeneficiaries(Pageable pageable) {
        return ResponseEntity.ok(beneficiaryService.getMyBeneficiaries(pageable));
    }
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDto> getCurrentUser() {
        UserDto userDto = userService.getCurrentUserProfile();
        return ResponseEntity.ok(userDto);
    }
}