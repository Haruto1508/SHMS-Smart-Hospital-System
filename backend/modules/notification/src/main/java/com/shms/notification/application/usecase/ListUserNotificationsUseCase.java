package com.shms.notification.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.notification.domain.model.Notification;
import com.shms.notification.infrastructure.persistence.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Lists notifications belonging to a specific user with server-side pagination.
 */
@Service
@RequiredArgsConstructor
public class ListUserNotificationsUseCase {

    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public PageResponse<Notification> execute(UUID userId, Pageable pageable) {
        return PaginationUtils.fromPage(
                notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable), n -> n);
    }
}
