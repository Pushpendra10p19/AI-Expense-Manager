package com.pushpendra.expensemanager.infrastructure.persistence.transaction;

import com.pushpendra.expensemanager.domain.exception.DomainException;
import com.pushpendra.expensemanager.infrastructure.persistence.jdbc.JdbcConnectionManager;
import java.sql.Connection; import java.sql.SQLException; import java.util.function.Function;

public final class TransactionManager {
    private final JdbcConnectionManager connections;
    public TransactionManager(JdbcConnectionManager connections) { this.connections = connections; }
    public <T> T execute(Function<Connection, T> work) { try (Connection connection = connections.getConnection()) { connection.setAutoCommit(false); try { T result = work.apply(connection); connection.commit(); return result; } catch (RuntimeException exception) { connection.rollback(); throw exception; } } catch (SQLException exception) { throw new DomainException("Database transaction failed", exception); } }
}
