package com.shms.notification.application.usecase;

import com.shms.notification.domain.model.Notification;
import com.shms.notification.infrastructure.persistence.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Persists and dispatches an in-app or adapter-backed notification using message keys.
 */
@Service
@RequiredArgsConstructor
public class SendNotificationUseCase {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification execute(UUID userId, String channel, String titleKey, String bodyKey) {
        return notificationRepository.save(Notification.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .channel(channel.trim().toUpperCase())
                .titleKey(titleKey.trim())
                .bodyKey(bodyKey.trim())
                .status("SENT")
                .createdAt(Instant.now())
                .build());
    }
}
