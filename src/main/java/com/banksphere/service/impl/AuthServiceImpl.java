package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.constant.MessageConstant;
import com.banksphere.dto.request.LoginRequest;
import com.banksphere.dto.request.RegisterRequest;
import com.banksphere.dto.response.AuthResponse;
import com.banksphere.entity.User;
import com.banksphere.exception.BusinessException;
import com.banksphere.mapper.AuthMapper;
import com.banksphere.mapper.UserMapper;
import com.banksphere.repository.UserRepository;
import com.banksphere.security.JwtService;
import com.banksphere.service.AuthService;
import com.banksphere.service.RefreshTokenService;
import com.banksphere.util.MessageUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletResponse;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final MessageUtils  messageUtils;

    @Audit(action = "REGISTER_USER", module = "AUTH", description = "Inscription d'un nouvel utilisateur")
    @Override
    public AuthResponse register(RegisterRequest request, HttpServletResponse response) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(MessageConstant.ERROR_EMAIL_ALREADY_EXISTS);
        }

        User user = userMapper.toEntityFromRegister(request);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        user = userRepository.save(user);

        String token = jwtService.generateToken(user);
        response.addHeader("Set-Cookie", jwtService.createAccessCookie(token).toString());

        return authMapper.toAuthResponse(user, MessageConstant.REGISTER_SUCCESS);
    }

    @Audit(action = "LOGIN_USER", module = "AUTH", description = "Connexion d'un utilisateur")
    @Override
    public AuthResponse login(LoginRequest dto , HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new BusinessException(MessageConstant.BADCREDENTIALS));

        // Génération des tokens
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        // Création du Refresh Token en base (révoque les anciens automatiquement)
        refreshTokenService.createRefreshToken(user.getId(), refreshToken,"Web", request.getRemoteAddr());

        // Ajout des cookies dans la réponse
        response.addCookie(jwtService.createAccessCookie(accessToken));
        response.addCookie(jwtService.createRefreshCookie(refreshToken));

        return authMapper.toAuthResponse(user, messageUtils.getMessage(MessageConstant.SUCCESS_LOGIN));
    }

    @Audit(action = "LOGOUT_USER", module = "AUTH", description = "Déconnexion utilisateur")
    @Override
    public void logout(HttpServletRequest request,HttpServletResponse response) {
        String refreshTokenStr = jwtService.extractRefreshTokenFromCookie(request);

        if (refreshTokenStr != null) {
            refreshTokenService.revokeRefreshToken(refreshTokenStr);
        }

        // Supprimer les cookies
        response.addHeader("Set-Cookie", jwtService.createEmptyAccessCookie().toString());
        response.addHeader("Set-Cookie", jwtService.createEmptyRefreshCookie().toString());

        log.info("Déconnexion réussie - Cookies supprimés");

   }


}