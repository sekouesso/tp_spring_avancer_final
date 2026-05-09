package com.banksphere.repository;
import com.banksphere.entity.Notification;
import com.banksphere.enums.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> , JpaSpecificationExecutor<Notification> {

    List<Notification> findByRecipientEmailOrderByCreatedAtDesc(String email);
    /**
     * Récupère les notifications d'un utilisateur (utilisé dans le service)
     */
    Page<Notification> findByRecipientEmail(String email, Pageable pageable);

    /**
     * Compte le nombre de notifications non lues (optionnel, mais utile)
     */
    long countByRecipientEmailAndStatus(String email, com.banksphere.enums.NotificationStatus status);

    /**
     * Compte le nombre total de notifications d'un utilisateur
     */
    long countByRecipientEmail(String email);

    /**
     * Notifications non lues (status QUEUED ou SENT mais pas encore vues)
     */
    Page<Notification> findByRecipientEmailAndStatus(String email, NotificationStatus status, Pageable pageable);

    /**
     * Supprime les anciennes notifications (utile pour un scheduler de nettoyage)
     */
    void deleteBySentAtBeforeAndStatus(java.time.LocalDateTime date, NotificationStatus status);
}