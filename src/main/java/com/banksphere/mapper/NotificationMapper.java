package com.banksphere.mapper;

import com.banksphere.dto.response.NotificationDto;
import com.banksphere.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationDto toDto(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getChannel(),
                notification.getSubject(),
                notification.getMessage(),
                notification.getStatus(),
                notification.getSentAt(),
                notification.getFailureReason(),
                notification.getTransaction() != null ? notification.getTransaction().getReference() : null
        );
    }
}