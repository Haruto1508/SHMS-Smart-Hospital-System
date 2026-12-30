package com.shms.hr.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.hr.domain.exception.HrErrorCode;
import com.shms.hr.domain.model.Payroll;
import com.shms.hr.infrastructure.persistence.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Creates a draft payroll record using exact {@link BigDecimal} currency math.
 */
@Service
@RequiredArgsConstructor
public class CreatePayrollUseCase {

    private final PayrollRepository payrollRepository;

    @Transactional
    public Payroll execute(String periodCode, BigDecimal totalAmount, String currency) {
        String normalizedPeriod = periodCode.trim().toUpperCase();
        if (payrollRepository.existsByPeriodCode(normalizedPeriod)) {
            throw new ConflictException(HrErrorCode.DUPLICATE_PERIOD);
        }
        return payrollRepository.save(Payroll.builder()
                .id(UUID.randomUUID())
                .periodCode(normalizedPeriod)
                .totalAmount(totalAmount)
                .currency(currency == null ? "VND" : currency.trim().toUpperCase())
                .status("DRAFT")
                .createdAt(Instant.now())
                .build());
    }
}
