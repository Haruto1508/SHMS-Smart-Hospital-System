package com.shms.reporting.infrastructure.persistence;

import com.shms.reporting.domain.model.DailyOperationalStats;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface DailyOperationalStatsRepository extends JpaRepository<DailyOperationalStats, LocalDate> {
    Page<DailyOperationalStats> findByStatDateBetweenOrderByStatDateDesc(LocalDate from, LocalDate to, Pageable pageable);
}
