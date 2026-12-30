package com.shms.app.config;

import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.boot.autoconfigure.orm.jpa.EntityManagerFactoryDependsOnPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.List;

/**
 * Runs isolated Flyway migrations per domain schema inside the single modular database ({@code shms_db}).
 *
 * <p>Each module keeps its own {@code flyway_schema_history} table inside its dedicated PostgreSQL
 * schema so migrations remain independent and easy to extract back into standalone microservices.
 */
@Slf4j
@Configuration
public class ModularFlywayConfig {

    private static final List<String> MODULE_SCHEMAS = List.of(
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

    @Bean(name = "modularFlywayInitializer", initMethod = "migrate")
    public ModularFlywayRunner modularFlywayInitializer(DataSource dataSource) {
        return new ModularFlywayRunner(dataSource, MODULE_SCHEMAS);
    }

    /**
     * Ensures all module schemas are migrated before Hibernate validates JPA entity mappings.
     */
    @Bean
    public static EntityManagerFactoryDependsOnPostProcessor modularFlywayDependsOnPostProcessor() {
        return new EntityManagerFactoryDependsOnPostProcessor("modularFlywayInitializer");
    }

    public static final class ModularFlywayRunner {
        private final DataSource dataSource;
        private final List<String> schemas;

        public ModularFlywayRunner(DataSource dataSource, List<String> schemas) {
            this.dataSource = dataSource;
            this.schemas = schemas;
        }

        public void migrate() {
            for (String schema : schemas) {
                log.info("Running Flyway migrations for module schema '{}'", schema);
                Flyway.configure()
                        .dataSource(dataSource)
                        .schemas(schema)
                        .defaultSchema(schema)
                        .locations("classpath:db/migration/" + schema)
                        .createSchemas(true)
                        .load()
                        .migrate();
            }
        }
    }
}
