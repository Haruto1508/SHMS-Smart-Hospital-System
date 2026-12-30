package com.shms.patient.infrastructure.persistence;

import com.shms.patient.domain.model.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Spring Data repository for {@link Patient}.
 */
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    boolean existsByKeycloakUserId(String keycloakUserId);

    boolean existsByFullNameIgnoreCaseAndDateOfBirthAndPhone(String fullName, LocalDate dateOfBirth, String phone);

    @Query("""
            SELECT p FROM Patient p
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(p.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.mrn) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR p.phone LIKE CONCAT('%', :keyword, '%'))
            """)
    Page<Patient> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
