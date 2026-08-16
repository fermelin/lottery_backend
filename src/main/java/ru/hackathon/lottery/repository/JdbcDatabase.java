package ru.hackathon.lottery.repository;

import ru.hackathon.lottery.service.TransactionRunner;
import java.sql.*;
import java.util.function.Supplier;

public class JdbcDatabase implements TransactionRunner {
    private final String url, user, password;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();
    public JdbcDatabase(String url, String user, String password) { this.url = url; this.user = user; this.password = password; }
    public Connection connection() throws SQLException { return current.get() != null ? current.get() : DriverManager.getConnection(url, user, password); }
    public boolean transactionalConnection() { return current.get() != null; }
    @Override public <T> T run(Supplier<T> action) {
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            connection.setAutoCommit(false); current.set(connection);
            try { T result = action.get(); connection.commit(); return result; }
            catch (RuntimeException e) { connection.rollback(); throw e; }
            finally { current.remove(); }
        } catch (SQLException e) { throw new IllegalStateException("Database error", e); }
    }
}
