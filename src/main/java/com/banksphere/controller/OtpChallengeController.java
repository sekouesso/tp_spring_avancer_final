package com.banksphere.controller;

import com.banksphere.dto.request.OtpValidationRequest;
import com.banksphere.dto.response.OtpResponse;
import com.banksphere.enums.OtpPurpose;
import com.banksphere.service.OtpChallengeService;
import com.banksphere.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/otp")
@RequiredArgsConstructor
public class OtpChallengeController {

    private final OtpChallengeService otpService;
    private final SecurityUtils securityUtils;

    /**
     * Génère un OTP (utilisé avant une opération sensible)
     */
    @PostMapping("/generate")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<OtpResponse> generateOtp(@RequestParam OtpPurpose purpose,
                                                   @RequestParam(required = false) Long transactionId) {
        Long userId = securityUtils.getCurrentUserId() /* récupérer userId du SecurityContext ou via @AuthenticationPrincipal */;
        return ResponseEntity.ok(otpService.generateAndSendOtp(userId, purpose, transactionId));
    }

    /**
     * Valide un OTP
     */
    @PostMapping("/validate")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Boolean> validateOtp(@Valid @RequestBody OtpValidationRequest request) {
        boolean isValid = otpService.validateOtp(request);
        return ResponseEntity.ok(isValid);
    }
}