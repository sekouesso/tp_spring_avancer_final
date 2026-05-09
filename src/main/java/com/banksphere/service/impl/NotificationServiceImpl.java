package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.constant.MessageConstant;
import com.banksphere.dto.response.NotificationDto;
import com.banksphere.entity.Notification;
import com.banksphere.entity.User;
import com.banksphere.enums.NotificationChannel;
import com.banksphere.enums.NotificationStatus;
import com.banksphere.exception.BusinessException;
import com.banksphere.mapper.NotificationMapper;
import com.banksphere.repository.NotificationRepository;
import com.banksphere.repository.UserRepository;
import com.banksphere.service.NotificationService;
import com.banksphere.util.MessageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;
    private final MessageUtils messageUtils;

    // ====================== ENVOI DE NOTIFICATIONS ======================

    @Audit(action = "SEND_TRANSFER_CONFIRMATION", module = "NOTIFICATION")
    @Override
    public Notification sendTransferConfirmation(Long recipientId, String reference, String amount, String destination) {
        User user = getUser(recipientId);

        String message = String.format("Votre virement de %s XOF (réf: %s) vers %s a été effectué avec succès.",
                amount, reference, destination);

        return createAndSendNotification(user, "Confirmation de virement", message, NotificationChannel.EMAIL);
    }

    @Audit(action = "SEND_OTP_NOTIFICATION", module = "NOTIFICATION")
    @Override
    public Notification sendOtpNotification(Long recipientId, String purpose) {
        User user = getUser(recipientId);

        String message = String.format("Votre code OTP pour %s a été envoyé. Il est valide pendant 5 minutes.", purpose);

        return createAndSendNotification(user, "Code OTP - BankSphere", message, NotificationChannel.SMS);
    }

    @Audit(action = "SEND_SECURITY_ALERT", module = "NOTIFICATION")
    @Override
    public Notification sendSecurityAlert(Long recipientId, String title, String message) {
        User user = getUser(recipientId);
        return createAndSendNotification(user, title, message, NotificationChannel.EMAIL);
    }

    @Async("notificationExecutor")
    @Audit(action = "SEND_NOTIFICATION_ASYNC", module = "NOTIFICATION")
    @Override
    public void sendNotificationAsync(Long recipientId, String subject, String message,
                                      NotificationChannel channel, Long transactionId) {
        User user = getUser(recipientId);
        createAndSendNotification(user, subject, message, channel);
    }

    // ====================== CONSULTATION ======================

    @Audit(action = "GET_MY_NOTIFICATIONS", module = "NOTIFICATION")
    @Override
    public Page<NotificationDto> getMyNotifications(Pageable pageable) {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationRepository.findByRecipientEmail(currentEmail, pageable)
                .map(notificationMapper::toDto);
    }

    @Audit(action = "GET_UNREAD_NOTIFICATIONS", module = "NOTIFICATION")
    @Override
    public Page<NotificationDto> getUnreadNotifications(Pageable pageable) {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationRepository.findByRecipientEmailAndStatus(
                        currentEmail, NotificationStatus.SENT, pageable)
                .map(notificationMapper::toDto);
    }

    @Override
    public long countMyNotifications() {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationRepository.countByRecipientEmail(currentEmail);
    }

    @Override
    public long countUnreadNotifications() {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationRepository.countByRecipientEmailAndStatus(currentEmail, NotificationStatus.SENT);
    }

    // ====================== NETTOYAGE ======================
    @Override
    public void cleanOldNotifications() {
        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        notificationRepository.deleteBySentAtBeforeAndStatus(oneMonthAgo, NotificationStatus.SENT);
    }

    // ====================== MÉTHODE PRIVÉE ======================
    private Notification createAndSendNotification(User user, String subject, String message, NotificationChannel channel) {
        Notification notif = new Notification();
        notif.setChannel(channel);
        notif.setSubject(subject);
        notif.setMessage(message);
        notif.setStatus(NotificationStatus.QUEUED);
        notif.setRecipient(user);

        notif = notificationRepository.save(notif);

        // Simulation d'envoi
        boolean success = simulateSend(notif);
        if (success) {
            notif.setStatus(NotificationStatus.SENT);
            notif.setSentAt(LocalDateTime.now());
        } else {
            notif.setStatus(NotificationStatus.FAILED);
            notif.setFailureReason("Échec d'envoi");
        }

        return notificationRepository.save(notif);
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(messageUtils.getMessage(MessageConstant.ERROR_USER_NOT_FOUND)));
    }

    private boolean simulateSend(Notification notif) {
        System.out.println("[NOTIFICATION] " + notif.getChannel() + " → " + notif.getRecipient().getEmail() +
                " | " + notif.getSubject());
        return true;
    }
}