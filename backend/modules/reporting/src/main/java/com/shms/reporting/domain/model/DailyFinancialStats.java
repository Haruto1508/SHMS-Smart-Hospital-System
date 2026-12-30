package com.shms.reporting.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "daily_financial_stats")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyFinancialStats {
    @Id
    @Column(name = "stat_date")
    private LocalDate statDate;

    @Column(name = "total_invoiced", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalInvoiced;

    @Column(name = "total_paid", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalPaid;

    @Column(name = "total_refunded", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalRefunded;

    @Column(nullable = false, length = 10)
    private String currency;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
