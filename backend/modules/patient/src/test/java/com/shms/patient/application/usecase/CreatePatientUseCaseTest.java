package com.shms.patient.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.patient.domain.model.Patient;
import com.shms.patient.infrastructure.persistence.PatientIdentifierRepository;
import com.shms.patient.infrastructure.persistence.PatientRepository;
import com.shms.patient.presentation.request.CreatePatientRequest;
import com.shms.patient.presentation.response.PatientResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CreatePatientUseCase}.
 */
@ExtendWith(MockitoExtension.class)
class CreatePatientUseCaseTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientIdentifierRepository identifierRepository;

    @InjectMocks
    private CreatePatientUseCase useCase;

    @Test
    void execute_shouldCreatePatientWhenNoDuplicatesExist() {
        CreatePatientRequest request = new CreatePatientRequest();
        request.setFullName("  Tran Thi B  ");
        request.setDateOfBirth(LocalDate.of(1995, 5, 10));
        request.setGender("female");
        request.setPhone("091-234-5678");

        when(patientRepository.existsByFullNameIgnoreCaseAndDateOfBirthAndPhone(
                "Tran Thi B", request.getDateOfBirth(), "0912345678")).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        PatientResponse response = useCase.execute(request);

        assertNotNull(response.getId());
        assertNotNull(response.getMrn());
        assertEquals("Tran Thi B", response.getFullName());
        assertEquals("0912345678", response.getPhone());
        assertEquals("FEMALE", response.getGender());
    }

    @Test
    void execute_shouldThrowConflictWhenDuplicateProfileExists() {
        CreatePatientRequest request = new CreatePatientRequest();
        request.setFullName("Tran Thi B");
        request.setDateOfBirth(LocalDate.of(1995, 5, 10));
        request.setGender("FEMALE");
        request.setPhone("0912345678");

        when(patientRepository.existsByFullNameIgnoreCaseAndDateOfBirthAndPhone(
                "Tran Thi B", request.getDateOfBirth(), "0912345678")).thenReturn(true);

        assertThrows(ConflictException.class, () -> useCase.execute(request));
    }
}
