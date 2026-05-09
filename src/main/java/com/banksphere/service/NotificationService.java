package com.banksphere.service;

import com.banksphere.dto.response.NotificationDto;
import com.banksphere.entity.Notification;
import com.banksphere.enums.NotificationChannel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;

public interface NotificationService {

    Notification sendTransferConfirmation(Long recipientId, String reference, String amount, String destination);

    Notification sendOtpNotification(Long recipientId, String purpose);

    Notification sendSecurityAlert(Long recipientId, String title, String message);

    @Async("notificationExecutor")
    void sendNotificationAsync(Long recipientId, String subject, String message,
                               NotificationChannel channel, Long transactionId);
    /**
     * Liste paginée des notifications de l'utilisateur connecté
     */
    Page<NotificationDto> getMyNotifications(Pageable pageable);

    /**
     * Liste paginée des notifications non lues
     */
    Page<NotificationDto> getUnreadNotifications(Pageable pageable);

    /**
     * Nombre total de notifications de l'utilisateur
     */
    long countMyNotifications();

    /**
     * Nombre de notifications non lues
     */
    long countUnreadNotifications();

    /**
     * Nettoyage des anciennes notifications (à appeler via scheduler)
     */
    void cleanOldNotifications();
}