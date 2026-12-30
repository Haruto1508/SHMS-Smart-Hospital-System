package com.shms.diagnostic.infrastructure.persistence;

import com.shms.diagnostic.domain.model.Specimen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpecimenRepository extends JpaRepository<Specimen, UUID> {
}
