package com.shms.notification.presentation.controller;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.PageResponse;
import com.shms.notification.application.usecase.ListUserNotificationsUseCase;
import com.shms.notification.application.usecase.MarkMedicationTakenUseCase;
import com.shms.notification.application.usecase.MarkNotificationReadUseCase;
import com.shms.notification.application.usecase.ScheduleMedicationReminderUseCase;
import com.shms.notification.application.usecase.SendNotificationUseCase;
import com.shms.notification.domain.model.MedicationReminder;
import com.shms.notification.domain.model.Notification;
import com.shms.notification.infrastructure.persistence.MedicationReminderRepository;
import com.shms.common.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

/**
 * REST controller for notifications and patient medication reminders.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final SendNotificationUseCase sendUseCase;
    private final ListUserNotificationsUseCase listUseCase;
    private final MarkNotificationReadUseCase markReadUseCase;
    private final ScheduleMedicationReminderUseCase scheduleReminderUseCase;
    private final MarkMedicationTakenUseCase markTakenUseCase;
    private final MedicationReminderRepository reminderRepository;
    private final MessageResolver messageResolver;

    @GetMapping("/reminders")
    public ResponseEntity<ApiResponse<PageResponse<MedicationReminder>>> listReminders(
            @RequestParam UUID patientId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("notification.list"),
                PaginationUtils.fromPage(reminderRepository.findByPatientIdOrderByScheduledAtAsc(patientId, pageable), r -> r)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM', 'ADMIN', 'STAFF_COORDINATOR')")
    public ResponseEntity<ApiResponse<Notification>> send(
            @RequestParam UUID userId,
            @RequestParam String channel,
            @RequestParam String titleKey,
            @RequestParam String bodyKey) {
        Notification data = sendUseCase.execute(userId, channel, titleKey, bodyKey);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("notification.sent"), data));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Notification>>> list(@RequestParam UUID userId, Pageable pageable) {
        PageResponse<Notification> data = listUseCase.execute(userId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("notification.list"), data));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Notification>> markRead(@PathVariable UUID id) {
        Notification data = markReadUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("notification.read"), data));
    }

    @PostMapping("/reminders")
    @PreAuthorize("hasAnyRole('SYSTEM', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<MedicationReminder>> scheduleReminder(
            @RequestParam UUID patientId,
            @RequestParam UUID prescriptionId,
            @RequestParam String medicationName,
            @RequestParam Instant scheduledAt) {
        MedicationReminder data = scheduleReminderUseCase.execute(patientId, prescriptionId, medicationName, scheduledAt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("notification.reminder.scheduled"), data));
    }

    @PostMapping("/reminders/{id}/taken")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<MedicationReminder>> markTaken(@PathVariable UUID id) {
        MedicationReminder data = markTakenUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("notification.reminder.taken"), data));
    }
}
