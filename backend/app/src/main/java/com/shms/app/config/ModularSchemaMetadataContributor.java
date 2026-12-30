package com.shms.app.config;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.boot.ResourceStreamLocator;
import org.hibernate.boot.spi.AdditionalMappingContributions;
import org.hibernate.boot.spi.AdditionalMappingContributor;
import org.hibernate.boot.spi.InFlightMetadataCollector;
import org.hibernate.boot.spi.MetadataBuildingContext;
import org.hibernate.mapping.PersistentClass;

import java.util.Set;

/**
 * Assigns each JPA entity table to its owning module's PostgreSQL schema inside the modular monolith.
 *
 * <p>Registered exclusively inside {@code shms-app} via {@code META-INF/services}, so individual
 * domain modules keep schema-agnostic {@code @Table(name = "...")} annotations and continue working
 * against standalone per-service databases unchanged.
 */
@Slf4j
public class ModularSchemaMetadataContributor implements AdditionalMappingContributor {

    private static final String BASE_PREFIX = "com.shms.";
    private static final Set<String> MODULE_SCHEMAS = Set.of(
            "organization",
            "patient",
            "hr",
            "scheduling",
            "appointment",
            "reception",
            "clinical",
            "diagnostic",
            "workflow",
            "billing",
            "pharmacy",
            "notification",
            "cms",
            "reporting"
    );

    @Override
    public String getContributorName() {
        return "shms-modular-schema-contributor";
    }

    @Override
    public void contribute(
            AdditionalMappingContributions contributions,
            InFlightMetadataCollector metadataCollector,
            ResourceStreamLocator resourceStreamLocator,
            MetadataBuildingContext buildingContext
    ) {
        int assigned = 0;
        for (PersistentClass entity : metadataCollector.getEntityBindings()) {
            String schema = resolveModuleSchema(entity.getClassName());
            if (schema != null && entity.getTable() != null && entity.getTable().getSchema() == null) {
                entity.getTable().setSchema(schema);
                assigned++;
            }
        }
        log.info("ModularSchemaMetadataContributor assigned {} JPA entity tables to their module schemas", assigned);
    }

    private String resolveModuleSchema(String className) {
        if (className == null || !className.startsWith(BASE_PREFIX)) {
            return null;
        }
        String remainder = className.substring(BASE_PREFIX.length());
        int dot = remainder.indexOf('.');
        if (dot <= 0) {
            return null;
        }
        String module = remainder.substring(0, dot);
        return MODULE_SCHEMAS.contains(module) ? module : null;
    }
}
