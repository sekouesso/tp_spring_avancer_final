package com.banksphere.dto.response;

import com.banksphere.constant.MessageConstant;
import com.banksphere.exception.BusinessException;
import com.banksphere.util.MessageUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalResponseWrapper implements ResponseBodyAdvice<Object> {

    private final MessageUtils messageUtils;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // Appliquer ce wrapper à toutes les réponses de tous les contrôleurs
        // (Vous pourriez ajouter de la logique pour exclure certains contrôleurs si besoin)
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request,
                                  ServerHttpResponse response) {
        if (body instanceof Resource || body instanceof byte[]) {
            return body;
        }

        // Si la réponse est déjà une ApiResponse (ex: une erreur gérée), ne pas la wrapper à nouveau
        if (body instanceof ApiResponse<?>) {
            return body;
        }

        // C'est ici que vous emballez la réponse originale
        // Le "body" est ce que votre contrôleur a retourné (ex: un CompteBancaireDTO)
        return new ApiResponse<>(body);
    }

    @ExceptionHandler(Exception.class) // Gère toutes les exceptions non capturées
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // Met le code HTTP à 500
    public ApiResponse<Object> handleGlobalException(Exception ex) {
        // Utilise notre wrapper pour formater l'erreur
        return ApiResponse.error("Erreur serveur : " + ex.getMessage());
    }

    // On peut ajouter des gestionnaires plus spécifiques
    @ExceptionHandler(RuntimeException.class) // Exemple pour une ressource non trouvée
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Object> handleNotFound(RuntimeException ex) {
        return ApiResponse.error(ex.getMessage());
    }

    // 1. Gérer les entités non trouvées (ex: findById qui échoue)
    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Object> handleNotFound(EntityNotFoundException ex) {

        return  ApiResponse.error(ex.getMessage());
    }

    // 2. Gérer les erreurs de logique métier (ex: doublons, conflits d'horaires)
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Object> handleBusinessLogic(IllegalStateException ex) {

        return ApiResponse.error(ex.getMessage());
    }

    // 3. Gérer les erreurs de validation (ex: @Valid sur les DTOs)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        return ApiResponse.errors(errors);
    }

    // ====================== 401 - Unauthorized ======================
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResponse<Object> handleBadCredentials(BadCredentialsException ex) {
        log.warn("Tentative de connexion avec de mauvaises identifiants");
        return ApiResponse.error(messageUtils.getMessage(MessageConstant.ERROR_INVALID_CREDENTIALS));
    }

    // ====================== BusinessException ======================
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Object> handleBusinessException(BusinessException ex) {
        log.warn("Erreur métier : {}", ex.getMessage());
        return ApiResponse.error(ex.getMessage());
    }

    // ====================== 403 - Forbidden ======================
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Object> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Accès refusé : {}", ex.getMessage());
        return ApiResponse.error(messageUtils.getMessage(MessageConstant.ERROR_FORBIDDEN));
    }

}