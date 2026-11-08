package dev.southside.server;

import com.zaxxer.hikari.*;
import org.flywaydb.core.Flyway;
import java.sql.*;
import java.util.*;

public final class Database implements AutoCloseable {
    private final HikariDataSource pool;
    @FunctionalInterface public interface Work<T> {T run(Connection c) throws Exception;}
    public Database(String url,String user,String password) {
        HikariConfig c=new HikariConfig();
        c.setJdbcUrl(url);c.setUsername(user);c.setPassword(password);
        c.setMaximumPoolSize(6);c.setMinimumIdle(1);c.setConnectionTimeout(5000);
        pool=new HikariDataSource(c);
        Flyway.configure().dataSource(pool).load().migrate();
    }
    public <T>T tx(Work<T> work) {
        try(Connection c=pool.getConnection()) {
            c.setAutoCommit(false);
            try {T value=work.run(c);c.commit();return value;}
            catch(Exception e) {c.rollback();if(e instanceof RuntimeException r) throw r;throw new IllegalStateException(e);}
        } catch(SQLException e) {throw new IllegalStateException(e);}
    }
    public static int exec(Connection c,String sql,Object...args) throws SQLException {
        try(PreparedStatement p=statement(c,sql,args)) {return p.executeUpdate();}
    }
    public static List<Row> rows(Connection c,String sql,Object...args) throws SQLException {
        try(PreparedStatement p=statement(c,sql,args);ResultSet rs=p.executeQuery()) {
            List<Row> out=new ArrayList<>();
            while(rs.next()) {
                Row row=new Row();
                for(int i=1;i<=rs.getMetaData().getColumnCount();i++) row.put(rs.getMetaData().getColumnLabel(i).toLowerCase(Locale.ROOT),rs.getObject(i));
                out.add(row);
            }
            return out;
        }
    }
    public static Row one(Connection c,String sql,Object...args) throws SQLException {
        List<Row> rows=rows(c,sql,args);return rows.isEmpty()?null:rows.getFirst();
    }
    private static PreparedStatement statement(Connection c,String sql,Object...args) throws SQLException {
        PreparedStatement p=c.prepareStatement(sql);
        for(int i=0;i<args.length;i++) p.setObject(i+1,args[i]);
        return p;
    }
    public static final class Row extends LinkedHashMap<String,Object> {
        public String s(String k){return (String)get(k);}
        public long n(String k){return ((Number)get(k)).longValue();}
        public boolean b(String k){return Boolean.TRUE.equals(get(k));}
    }
    public void close(){pool.close();}
}
