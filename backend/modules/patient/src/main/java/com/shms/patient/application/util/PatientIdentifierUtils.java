package com.shms.patient.application.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Utility helpers for generating medical record numbers (MRN)
 * and normalizing patient contact/identity values for duplicate checks.
 */
public final class PatientIdentifierUtils {

    private static final DateTimeFormatter MRN_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private PatientIdentifierUtils() {
        // Utility class
    }

    /**
     * Generates a unique human-readable MRN such as {@code MRN-20261229-A1B2C3D4}.
     */
    public static String generateMrn(LocalDate date) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
        return "MRN-" + date.format(MRN_DATE_FORMAT) + "-" + suffix;
    }

    /**
     * Normalizes a phone number by keeping digits only.
     */
    public static String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.replaceAll("[^0-9]", "");
    }

    /**
     * Trims and lowercases an email address for consistent comparison.
     */
    public static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Trims and collapses whitespace in a patient full name.
     */
    public static String normalizeName(String fullName) {
        if (fullName == null) {
            return "";
        }
        return fullName.trim().replaceAll("\\s+", " ");
    }
}
