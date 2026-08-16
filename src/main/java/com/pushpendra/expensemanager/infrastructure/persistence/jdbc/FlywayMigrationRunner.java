package com.pushpendra.expensemanager.infrastructure.persistence.jdbc;

import com.pushpendra.expensemanager.infrastructure.config.AppConfiguration;
import org.flywaydb.core.Flyway;

public final class FlywayMigrationRunner {
    private final AppConfiguration configuration;
    public FlywayMigrationRunner(AppConfiguration configuration) { this.configuration = configuration; }
    public void migrate() { if (Boolean.parseBoolean(configuration.value("flyway.enabled"))) Flyway.configure().dataSource(configuration.required("db.url"), configuration.required("db.username"), configuration.value("db.password")).locations(configuration.value("flyway.locations")).load().migrate(); }
}
