package com.pushpendra.expensemanager.infrastructure.persistence.jdbc;

import com.pushpendra.expensemanager.infrastructure.config.AppConfiguration;
import com.zaxxer.hikari.HikariConfig; import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection; import java.sql.SQLException;

public final class JdbcConnectionManager implements AutoCloseable {
    private final HikariDataSource dataSource;
    public JdbcConnectionManager(AppConfiguration configuration) { var config = new HikariConfig(); config.setJdbcUrl(configuration.required("db.url")); config.setUsername(configuration.required("db.username")); config.setPassword(configuration.value("db.password")); config.setMaximumPoolSize(configuration.integer("db.pool.maximum-size")); config.setMinimumIdle(configuration.integer("db.pool.minimum-idle")); config.setConnectionTimeout(configuration.integer("db.pool.connection-timeout-ms")); config.setPoolName("expense-manager-pool"); this.dataSource = new HikariDataSource(config); }
    public Connection getConnection() throws SQLException { return dataSource.getConnection(); }
    @Override public void close() { dataSource.close(); }
}
