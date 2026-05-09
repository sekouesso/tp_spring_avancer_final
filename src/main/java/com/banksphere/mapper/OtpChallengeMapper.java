package com.banksphere.mapper;

import com.banksphere.dto.response.OtpResponse;
import com.banksphere.entity.OtpChallenge;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class OtpChallengeMapper {

    public OtpResponse toResponse(OtpChallenge otp) {
        long minutesLeft = java.time.Duration.between(LocalDateTime.now(), otp.getExpiresAt()).toMinutes();

        return new OtpResponse(
                "OTP généré avec succès",
                otp.getPurpose().name(),
                minutesLeft + " minutes restantes"
        );
    }
}