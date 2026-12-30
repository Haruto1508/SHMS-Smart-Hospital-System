package com.shms.diagnostic.application.util;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SpecimenCodeUtilsTest {

    @Test
    void generateSpecimenCode_shouldUseDatePrefix() {
        String code = SpecimenCodeUtils.generateSpecimenCode(Instant.parse("2026-12-29T10:00:00Z"));
        assertTrue(code.startsWith("SPC-20261229-"));
    }
}
