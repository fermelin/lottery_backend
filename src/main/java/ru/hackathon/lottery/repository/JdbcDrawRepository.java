package ru.hackathon.lottery.repository;

import ru.hackathon.lottery.domain.*;
import java.sql.*;
import java.time.Instant;
import java.util.*;

public class JdbcDrawRepository implements DrawRepository {
    private final JdbcDatabase db;
    public JdbcDrawRepository(JdbcDatabase db) { this.db = db; }
    public Draw save(Draw draw) {
        String sql = "INSERT INTO draws(status) VALUES (?) RETURNING id,status,winning_numbers,created_at,completed_at";
        return queryOne(sql, statement -> statement.setString(1, draw.status().name()));
    }
    public Optional<Draw> findById(long id) { return queryOptional("SELECT * FROM draws WHERE id=?", s -> s.setLong(1, id)); }
    public List<Draw> findActive() {
        try { Connection c = db.connection(); try (PreparedStatement s = c.prepareStatement("SELECT * FROM draws WHERE status='ACTIVE' ORDER BY id")) {
            List<Draw> result = new ArrayList<>(); try (ResultSet rs = s.executeQuery()) { while (rs.next()) result.add(map(rs)); } return result;
        } finally { if (!db.transactionalConnection()) c.close(); } } catch (SQLException e) { throw new IllegalStateException("Database error", e); }
    }
    public Draw complete(long id, List<Integer> numbers) {
        return queryOne("UPDATE draws SET status='COMPLETED', winning_numbers=?, completed_at=now() WHERE id=? RETURNING *", s -> {
            s.setArray(1, s.getConnection().createArrayOf("integer", numbers.toArray())); s.setLong(2, id);
        });
    }
    private Optional<Draw> queryOptional(String sql, Binder binder) {
        try { Connection c = db.connection(); try (PreparedStatement s = c.prepareStatement(sql)) { binder.bind(s); try (ResultSet rs = s.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); } }
        finally { if (!db.transactionalConnection()) c.close(); } } catch (SQLException e) { throw new IllegalStateException("Database error", e); }
    }
    private Draw queryOne(String sql, Binder binder) { return queryOptional(sql, binder).orElseThrow(() -> new IllegalStateException("Database write returned no row")); }
    private Draw map(ResultSet rs) throws SQLException { Array a = rs.getArray("winning_numbers"); return new Draw(rs.getLong("id"), DrawStatus.valueOf(rs.getString("status")), a == null ? null : Arrays.stream((Integer[]) a.getArray()).toList(), rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("completed_at") == null ? null : rs.getTimestamp("completed_at").toInstant()); }
    @FunctionalInterface private interface Binder { void bind(PreparedStatement statement) throws SQLException; }
}
