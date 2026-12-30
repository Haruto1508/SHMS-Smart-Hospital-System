package com.shms.appointment.application.job;

import com.shms.appointment.domain.model.AppointmentSlot;
import com.shms.appointment.domain.model.SlotHold;
import com.shms.appointment.infrastructure.persistence.AppointmentSlotRepository;
import com.shms.appointment.infrastructure.persistence.SlotHoldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Periodically releases expired slot holds so capacity becomes available again.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExpireSlotHoldsJob {

    private final SlotHoldRepository holdRepository;
    private final AppointmentSlotRepository slotRepository;

    @Scheduled(fixedDelayString = "60000")
    @Transactional
    public void releaseExpiredHolds() {
        List<SlotHold> expired = holdRepository.findByStatusAndExpiresAtBefore("HELD", Instant.now());
        for (SlotHold hold : expired) {
            SlotHold lockedHold = holdRepository.findByIdForUpdate(hold.getId()).orElse(null);
            if (lockedHold == null || !"HELD".equals(lockedHold.getStatus())) {
                continue;
            }
            lockedHold.setStatus("EXPIRED");
            holdRepository.save(lockedHold);

            AppointmentSlot slot = slotRepository.findByIdForUpdate(lockedHold.getSlotId()).orElse(null);
            if (slot != null) {
                slot.setHeldCount(Math.max(0, slot.getHeldCount() - 1));
                slotRepository.save(slot);
            }
        }
        if (!expired.isEmpty()) {
            log.info("Released {} expired slot hold(s)", expired.size());
        }
    }
}
