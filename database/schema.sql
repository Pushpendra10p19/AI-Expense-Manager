-- Convenience schema for local inspection. Flyway migrations in src/main/resources/db/migration are authoritative.
-- Run Flyway rather than applying this file manually in production.
SOURCE ../../src/main/resources/db/migration/V001__create_core_schema.sql;
SOURCE ../../src/main/resources/db/migration/V002__seed_system_categories.sql;
