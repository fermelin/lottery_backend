package ru.hackathon.lottery.repository;

import ru.hackathon.lottery.domain.*;
import java.sql.*;
import java.util.*;

public class JdbcTicketRepository implements TicketRepository {
    private final JdbcDatabase db;
    public JdbcTicketRepository(JdbcDatabase db) { this.db = db; }
    public Ticket save(Ticket ticket) { return queryOne("INSERT INTO tickets(draw_id,user_id,numbers,status) VALUES (?,?,?,?) RETURNING *", s -> { s.setLong(1,ticket.drawId()); s.setString(2,ticket.userId()); s.setArray(3,s.getConnection().createArrayOf("integer",ticket.numbers().toArray())); s.setString(4,ticket.status().name()); }); }
    public Optional<Ticket> findById(long id) { return queryOptional("SELECT * FROM tickets WHERE id=?", s -> s.setLong(1,id)); }
    public void updateStatuses(long drawId, List<Integer> winning) { execute("UPDATE tickets SET status=CASE WHEN numbers=? THEN 'WIN' ELSE 'LOSE' END WHERE draw_id=? AND status='PENDING'", s -> { s.setArray(1,s.getConnection().createArrayOf("integer",winning.toArray())); s.setLong(2,drawId); }); }
    private Optional<Ticket> queryOptional(String sql, Binder b) { try { Connection c=db.connection(); try(PreparedStatement s=c.prepareStatement(sql)){b.bind(s);try(ResultSet rs=s.executeQuery()){return rs.next()?Optional.of(map(rs)):Optional.empty();}} finally {if(!db.transactionalConnection())c.close();} } catch(SQLException e){throw new IllegalStateException("Database error",e);} }
    private Ticket queryOne(String sql,Binder b){return queryOptional(sql,b).orElseThrow(()->new IllegalStateException("Database write returned no row"));}
    private void execute(String sql,Binder b){try{Connection c=db.connection();try(PreparedStatement s=c.prepareStatement(sql)){b.bind(s);s.executeUpdate();}finally{if(!db.transactionalConnection())c.close();}}catch(SQLException e){throw new IllegalStateException("Database error",e);}}
    private Ticket map(ResultSet rs)throws SQLException{Array a=rs.getArray("numbers");return new Ticket(rs.getLong("id"),rs.getLong("draw_id"),rs.getString("user_id"),Arrays.stream((Integer[])a.getArray()).toList(),TicketStatus.valueOf(rs.getString("status")),rs.getTimestamp("created_at").toInstant());}
    @FunctionalInterface private interface Binder {void bind(PreparedStatement s)throws SQLException;}
}
