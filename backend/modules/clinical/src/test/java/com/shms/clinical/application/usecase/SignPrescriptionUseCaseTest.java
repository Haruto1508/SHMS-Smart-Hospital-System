package com.shms.clinical.application.usecase;

import com.shms.clinical.domain.model.Prescription;
import com.shms.clinical.infrastructure.persistence.PrescriptionRepository;
import com.shms.common.exception.ConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SignPrescriptionUseCaseTest {

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @InjectMocks
    private SignPrescriptionUseCase useCase;

    @Test
    void execute_shouldSignDraftPrescription() {
        UUID id = UUID.randomUUID();
        Prescription rx = Prescription.builder().id(id).status("DRAFT").build();
        when(prescriptionRepository.findById(id)).thenReturn(Optional.of(rx));
        when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(inv -> inv.getArgument(0));

        Prescription signed = useCase.execute(id);
        assertEquals("SIGNED", signed.getStatus());
        assertNotNull(signed.getSignedAt());
    }

    @Test
    void execute_shouldRejectAlreadySignedPrescription() {
        UUID id = UUID.randomUUID();
        Prescription rx = Prescription.builder().id(id).status("SIGNED").build();
        when(prescriptionRepository.findById(id)).thenReturn(Optional.of(rx));
        assertThrows(ConflictException.class, () -> useCase.execute(id));
    }
}
