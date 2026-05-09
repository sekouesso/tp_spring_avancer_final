package com.banksphere.controller;

import com.banksphere.dto.response.NotificationDto;
import com.banksphere.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Récupère toutes les notifications de l'utilisateur connecté (paginé)
     */
    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Page<NotificationDto>> getMyNotifications(Pageable pageable) {
        Page<NotificationDto> notifications = notificationService.getMyNotifications(pageable);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Récupère uniquement les notifications non lues / en attente
     */
    @GetMapping("/unread")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Page<NotificationDto>> getUnreadNotifications(Pageable pageable) {
        Page<NotificationDto> notifications = notificationService.getUnreadNotifications(pageable);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Nombre total de notifications de l'utilisateur connecté
     */
    @GetMapping("/count")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Long> countMyNotifications() {
        long count = notificationService.countMyNotifications();
        return ResponseEntity.ok(count);
    }

    /**
     * Nombre de notifications non lues
     */
    @GetMapping("/unread/count")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Long> countUnreadNotifications() {
        long count = notificationService.countUnreadNotifications();
        return ResponseEntity.ok(count);
    }

    /**
     * Nettoyage des anciennes notifications (endpoint admin ou scheduler)
     * Accessible uniquement par ADMIN
     */
    @DeleteMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cleanOldNotifications() {
        notificationService.cleanOldNotifications();
        return ResponseEntity.noContent().build();
    }
}