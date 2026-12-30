package com.shms.diagnostic.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.diagnostic.domain.exception.DiagnosticErrorCode;
import com.shms.diagnostic.domain.model.DiagnosticResult;
import com.shms.diagnostic.infrastructure.persistence.DiagnosticResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Verifies and releases a diagnostic result.
 * Only an authorized {@code DIAGNOSTIC_REVIEWER} may invoke this transition.
 */
@Service
@RequiredArgsConstructor
public class VerifyDiagnosticResultUseCase {

    private final DiagnosticResultRepository resultRepository;

    @Transactional
    public DiagnosticResult execute(UUID resultId, UUID reviewerId) {
        DiagnosticResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException(DiagnosticErrorCode.RESULT_NOT_FOUND));

        if (!"PENDING_VERIFICATION".equals(result.getStatus())) {
            throw new ConflictException(DiagnosticErrorCode.INVALID_STATE);
        }

        result.setStatus("RELEASED");
        result.setVerifiedBy(reviewerId);
        result.setVerifiedAt(Instant.now());
        return resultRepository.save(result);
    }
}
