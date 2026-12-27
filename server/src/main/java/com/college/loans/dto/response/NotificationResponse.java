package com.college.loans.dto.response;

import com.college.loans.entity.Notification;
import com.college.loans.entity.NotificationType;
import java.time.LocalDateTime;

public record NotificationResponse(Long id, NotificationType type, String message, LocalDateTime createdAt) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getType(),
                notification.getMessage(), notification.getCreatedAt());
    }
}
