package com.banksphere.aspect;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.entity.AuditLog;
import com.banksphere.entity.User;
import com.banksphere.enums.AuditResult;
import com.banksphere.repository.AuditLogRepository;
import com.banksphere.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;     // ← Injecté ici

    @Pointcut("@annotation(audit)")
    public void auditPointcut(Audit audit) {}

    @AfterReturning(pointcut = "auditPointcut(audit)", returning = "result")
    public void logSuccess(JoinPoint joinPoint, Audit audit, Object result) {
        saveAuditLog(joinPoint, audit, AuditResult.SUCCESS, null);
    }

    @AfterThrowing(pointcut = "auditPointcut(audit)", throwing = "ex")
    public void logFailure(JoinPoint joinPoint, Audit audit, Exception ex) {
        saveAuditLog(joinPoint, audit, AuditResult.FAILURE, ex.getMessage());
    }

    private void saveAuditLog(JoinPoint joinPoint, Audit audit, AuditResult result, String errorMessage) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

            String email = "ANONYMOUS";
            User actor = null;

            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                email = authentication.getName();

                // Chargement de l'utilisateur complet pour remplir le champ actor
                actor = userRepository.findByEmail(email).orElse(null);
            }

            AuditLog auditLog = new AuditLog();
            auditLog.setEventDate(LocalDateTime.now());
            auditLog.setAction(audit.action().isBlank() ? joinPoint.getSignature().getName() : audit.action());
            auditLog.setResult(result);
            auditLog.setModule(audit.module());
            auditLog.setDetails(audit.description().isBlank()
                    ? "Méthode : " + joinPoint.getSignature().getName()
                    : audit.description());

            auditLog.setIpAddress(request.getRemoteAddr());
            auditLog.setUserAgent(request.getHeader("User-Agent"));
            auditLog.setCorrelationId(request.getHeader("X-Correlation-ID"));

            auditLog.setActor(actor);                    // ← Maintenant rempli !
            // auditLog.setActorEmail(email);            // tu peux garder ce champ si tu veux un fallback

            if (errorMessage != null) {
                auditLog.setDetails(auditLog.getDetails() + " | Erreur : " + errorMessage);
            }

            auditLogRepository.save(auditLog);

            log.info("Audit enregistré → Action: {} | User: {} | Résultat: {}",
                    auditLog.getAction(), email, result);

        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de l'audit", e);
        }
    }
}