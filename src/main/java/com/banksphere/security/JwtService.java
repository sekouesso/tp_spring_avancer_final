package com.banksphere.security;

import com.banksphere.config.AppProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration:86400000}")           // Access Token → 24h par défaut
    private long accessTokenExpirationMs;

    @Value("${jwt.refresh.expiration:604800000}") // Refresh Token → 7 jours par défaut
    private long refreshTokenExpirationMs;

    @Value("${jwt.cookie-name:jwt-token}")
    private String accessCookieName;

    @Value("${jwt.refresh.cookie-name:refresh-token}")
    private String refreshCookieName;

    @Value("${jwt.cookie-secure:false}")
    private boolean cookieSecure;

    @Value("${jwt.cookie-same-site:Lax}")
    private String cookieSameSite;

    //private SecretKey getSigningKey() {
    //    return Keys.hmacShaKeyFor(secret.getBytes());
    //}
    private final AppProperties appProperties;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(appProperties.getJwtToken().getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // ====================== ACCESS TOKEN ======================
    public String generateToken(Authentication authentication) {
        String email = authentication.getName();
        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);

        return Jwts.builder()
                .subject(email)
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + appProperties.getJwtToken().getAccessTokenExpirationMs()))
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    public String generateToken(com.banksphere.entity.User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", user.getRoles().stream()
                .map(role -> "ROLE_" + role.getName())
                .collect(Collectors.toSet()));

        return Jwts.builder()
                .subject(user.getEmail())
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + appProperties.getJwtToken().getAccessTokenExpirationMs()))
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    /**
     * Méthode utilisée lors du refresh token
     */
    public String generateTokenFromEmail(String email) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + appProperties.getJwtToken().getAccessTokenExpirationMs()))
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    // ====================== REFRESH TOKEN ======================
    public String generateRefreshToken(com.banksphere.entity.User user) {
        return Jwts.builder()
                .subject(user.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + appProperties.getJwtToken().getRefreshTokenExpirationMs()))
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    // ====================== COOKIES ======================
    public ResponseCookie createAccessCookiet(String token) {
        return ResponseCookie.from(appProperties.getJwtToken().getAccessCookieName(), token)
                .httpOnly(true)
                .secure(appProperties.getJwtToken().isCookieSecure())
                .sameSite(appProperties.getJwtToken().getCookieSameSite())
                .path("/")
                .maxAge(appProperties.getJwtToken().getCookieMaxAge())
                .build();
    }

    public ResponseCookie createRefreshCookiet(String refreshToken) {
        return ResponseCookie.from(appProperties.getJwtToken().getRefreshCookieName(), refreshToken)
                .httpOnly(true)
                .secure(appProperties.getJwtToken().isCookieSecure())
                .sameSite(appProperties.getJwtToken().getCookieSameSite())
                .path("/")
                .maxAge(appProperties.getJwtToken().getRefreshTokenExpirationMs() / 1000)
                .build();
    }

    public Cookie createAccessCookie(String token) {
        Cookie cookie = new Cookie(appProperties.getJwtToken().getAccessCookieName(), token);
        cookie.setHttpOnly(true);
        cookie.setSecure(appProperties.getJwtToken().isCookieSecure());
        cookie.setPath("/");
        cookie.setMaxAge((int) (appProperties.getJwtToken().getAccessTokenExpirationMs() / 1000));
        return cookie;
    }

    public Cookie createRefreshCookie(String token) {
        Cookie cookie = new Cookie(appProperties.getJwtToken().getRefreshCookieName(), token);
        cookie.setHttpOnly(true);
        cookie.setSecure(appProperties.getJwtToken().isCookieSecure());
        cookie.setPath("/");
        cookie.setMaxAge((int) (appProperties.getJwtToken().getRefreshTokenExpirationMs() / 1000));
        return cookie;
    }

    public ResponseCookie createEmptyAccessCookie() {
        return ResponseCookie.from(appProperties.getJwtToken().getAccessCookieName(), "")
                .httpOnly(true)
                .secure(appProperties.getJwtToken().isCookieSecure())
                .sameSite(appProperties.getJwtToken().getCookieSameSite())
                .path("/")
                .maxAge(0)
                .build();
    }

    public ResponseCookie createEmptyRefreshCookie() {
        return ResponseCookie.from(appProperties.getJwtToken().getRefreshCookieName(), "")
                .httpOnly(true)
                .secure(appProperties.getJwtToken().isCookieSecure())
                .sameSite(appProperties.getJwtToken().getCookieSameSite())
                .path("/")
                .maxAge(0)
                .build();
    }

    // ====================== EXTRACTION ======================
    public String extractJwtFromCookie(HttpServletRequest request) {
        return extractCookie(request, appProperties.getJwtToken().getAccessCookieName());
    }

    public String extractRefreshTokenFromCookie(HttpServletRequest request) {
        return extractCookie(request, appProperties.getJwtToken().getRefreshCookieName());
    }

    private String extractCookie(HttpServletRequest request, String cookieName) {
        if (request.getCookies() != null) {
            for (var cookie : request.getCookies()) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String extractUsername(String token) {
        return Jwts.parser().verifyWith(getSigningKey()).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }
}