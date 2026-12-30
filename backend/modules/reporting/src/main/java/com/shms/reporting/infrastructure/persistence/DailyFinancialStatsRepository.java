package com.shms.reporting.infrastructure.persistence;

import com.shms.reporting.domain.model.DailyFinancialStats;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface DailyFinancialStatsRepository extends JpaRepository<DailyFinancialStats, LocalDate> {
    Page<DailyFinancialStats> findByStatDateBetweenOrderByStatDateDesc(LocalDate from, LocalDate to, Pageable pageable);
}
