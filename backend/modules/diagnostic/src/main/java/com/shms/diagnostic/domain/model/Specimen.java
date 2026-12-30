package com.shms.diagnostic.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "specimens")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Specimen {
    @Id
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "specimen_code", nullable = false, unique = true, length = 60)
    private String specimenCode;

    @Column(name = "specimen_type", nullable = false, length = 60)
    private String specimenType;

    @Column(name = "quality_status", nullable = false, length = 30)
    private String qualityStatus;

    @Column(name = "collected_by", nullable = false)
    private UUID collectedBy;

    @Column(name = "collected_at", nullable = false)
    private Instant collectedAt;
}
