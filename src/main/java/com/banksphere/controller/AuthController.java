package com.banksphere.controller;

import com.banksphere.dto.request.LoginRequest;
import com.banksphere.dto.request.RegisterRequest;
import com.banksphere.dto.response.AuthResponse;
import com.banksphere.mapper.AuthMapper;
import com.banksphere.mapper.UserMapper;
import com.banksphere.security.JwtService;
import com.banksphere.service.AuthService;
import com.banksphere.service.RefreshTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentification", description = "Gestion de l'authentification et des tokens")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    @Operation(summary = "Inscription d'un nouvel utilisateur")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest dto, HttpServletResponse response) {
        AuthResponse authResponse = authService.register(dto, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }
    @Operation(summary = "Connexion utilisateur (pose les cookies JWT)")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest dto, HttpServletRequest request,
            HttpServletResponse response) {

        AuthResponse authResponse = authService.login(dto,request, response);
        return ResponseEntity.ok(authResponse);
    }
    /**
     * Endpoint pour rafraîchir le Access Token en utilisant le Refresh Token (cookie)
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(HttpServletRequest request, HttpServletResponse response) {

        String refreshTokenStr = jwtService.extractRefreshTokenFromCookie(request);

        log.info("Cookie refresh-token reçu : {}", refreshTokenStr != null ? "OUI (longueur=" + refreshTokenStr.length() + ")" : "NULL");

        if (refreshTokenStr == null || refreshTokenStr.isBlank()) {
            return ResponseEntity.status(401).body(new AuthResponse("Aucun refresh token dans les cookies", null, null));
        }

        boolean isValid = refreshTokenService.isValid(refreshTokenStr);
        log.info("Résultat de isValid() = {}", isValid);

        if (!isValid) {
            log.warn("Refresh token invalide ou expiré");
            response.addHeader("Set-Cookie", jwtService.createEmptyRefreshCookie().toString());
            return ResponseEntity.status(401).body(new AuthResponse("Refresh token invalide ou expiré", null, null));
        }


        // Récupérer l'utilisateur à partir du refresh token
        String email = jwtService.extractUsername(refreshTokenStr);

        // Générer un nouveau Access Token
        String newAccessToken = jwtService.generateTokenFromEmail(email);

        // Mettre à jour le cookie Access Token
        response.addHeader("Set-Cookie", jwtService.createAccessCookie(newAccessToken).toString());

        log.info("Access Token rafraîchi avec succès pour l'utilisateur : {}", email);

        return ResponseEntity.ok(new AuthResponse("Token rafraîchi avec succès", null, null));
    }
    @Operation(summary = "Déconnexion (supprime les cookies)")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request,HttpServletResponse response) {
        authService.logout(request,response);
        return ResponseEntity.ok().build();
    }
}
