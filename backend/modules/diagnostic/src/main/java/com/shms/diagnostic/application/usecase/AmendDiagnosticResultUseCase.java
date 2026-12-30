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
 * Amends a released diagnostic result by superseding the previous version and creating a new version.
 * Never overwrites clinical diagnostic history.
 */
@Service
@RequiredArgsConstructor
public class AmendDiagnosticResultUseCase {

    private final DiagnosticResultRepository resultRepository;

    @Transactional
    public DiagnosticResult execute(UUID previousResultId, String newSummary, UUID reviewerId) {
        DiagnosticResult previous = resultRepository.findById(previousResultId)
                .orElseThrow(() -> new ResourceNotFoundException(DiagnosticErrorCode.RESULT_NOT_FOUND));

        if (!"RELEASED".equals(previous.getStatus()) && !"AMENDED".equals(previous.getStatus())) {
            throw new ConflictException(DiagnosticErrorCode.INVALID_STATE);
        }

        previous.setStatus("SUPERSEDED");
        resultRepository.save(previous);

        Instant now = Instant.now();
        return resultRepository.save(DiagnosticResult.builder()
                .id(UUID.randomUUID())
                .orderId(previous.getOrderId())
                .resultVersion(previous.getResultVersion() + 1)
                .status("AMENDED")
                .summary(newSummary.trim())
                .objectStorageKey(previous.getObjectStorageKey())
                .submittedBy(reviewerId)
                .verifiedBy(reviewerId)
                .verifiedAt(now)
                .createdAt(now)
                .build());
    }
}
