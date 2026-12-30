package com.shms.notification.application.usecase;

import com.shms.common.exception.ResourceNotFoundException;
import com.shms.notification.domain.exception.NotificationErrorCode;
import com.shms.notification.domain.model.Notification;
import com.shms.notification.infrastructure.persistence.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Marks a notification as read with a timestamp.
 */
@Service
@RequiredArgsConstructor
public class MarkNotificationReadUseCase {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification execute(UUID notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(NotificationErrorCode.NOT_FOUND));
        if (notification.getReadAt() == null) {
            notification.setReadAt(Instant.now());
            notification.setStatus("READ");
            return notificationRepository.save(notification);
        }
        return notification;
    }
}
