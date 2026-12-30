package com.shms.hr.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.hr.domain.exception.HrErrorCode;
import com.shms.hr.domain.model.Payroll;
import com.shms.hr.infrastructure.persistence.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Approves a DRAFT or CALCULATED payroll period. Only ADMIN may finalize approval.
 */
@Service
@RequiredArgsConstructor
public class ApprovePayrollUseCase {

    private final PayrollRepository payrollRepository;

    @Transactional
    public Payroll execute(UUID payrollId, UUID approverId) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new ResourceNotFoundException(HrErrorCode.NOT_FOUND));
        if (!"DRAFT".equals(payroll.getStatus()) && !"CALCULATED".equals(payroll.getStatus())) {
            throw new ConflictException(HrErrorCode.INVALID_STATE);
        }
        payroll.setStatus("APPROVED");
        payroll.setApprovedBy(approverId);
        return payrollRepository.save(payroll);
    }
}
