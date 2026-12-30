package com.shms.hr.infrastructure.persistence;

import com.shms.hr.domain.model.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PayrollRepository extends JpaRepository<Payroll, UUID> {
    boolean existsByPeriodCode(String periodCode);
}
