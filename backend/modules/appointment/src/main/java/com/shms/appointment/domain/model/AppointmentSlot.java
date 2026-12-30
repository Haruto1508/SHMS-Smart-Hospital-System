package com.shms.appointment.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "appointment_slots")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentSlot {

    @Id
    private UUID id;

    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    @Column(name = "room_id", nullable = false)
    private UUID roomId;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "end_at", nullable = false)
    private Instant endAt;

    @Column(name = "total_capacity", nullable = false)
    private int totalCapacity;

    @Column(name = "booked_count", nullable = false)
    private int bookedCount;

    @Column(name = "held_count", nullable = false)
    private int heldCount;

    @Column(nullable = false, length = 30)
    private String status;

    @Version
    private int version;

    /** Returns remaining bookable seats accounting for both confirmed and held slots. */
    public int availableCapacity() {
        return totalCapacity - bookedCount - heldCount;
    }
}
