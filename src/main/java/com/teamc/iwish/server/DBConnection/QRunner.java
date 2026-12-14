package com.teamc.iwish.server.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.sql.Statement;

public class QRunner {

    @FunctionalInterface
    public interface TransactionWork<T> {
        T execute(Connection connection) throws SQLException;
    }

    public int update(String sql, Object... params) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setParams(statement, params);
            return statement.executeUpdate();
        }
    }

    public List<Map<String, Object>> query(String sql, Object... params) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return query(connection, sql, params);
        }
    }
    
    public int update(
            Connection connection,
            String sql,
            Object... params
    ) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setParams(statement, params);
            return statement.executeUpdate();
        }
    }

    public List<Map<String, Object>> query(
            Connection connection,
            String sql,
            Object... params
    ) throws SQLException {

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setParams(statement, params);
            
            try (ResultSet rs = statement.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                List<Map<String, Object>> rows = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        row.put(
                                meta.getColumnLabel(i),
                                rs.getObject(i)
                        );
                    }
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    public <T> T transaction(TransactionWork<T> work) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    ex.addSuppressed(rollbackException);
                }
                throw ex;
            } finally {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void execute(String sql) throws SQLException {

        try (Connection connection =
                DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);
        }
    }

    private void setParams(
            PreparedStatement statement,
            Object[] params
    ) throws SQLException {

        for (int i = 0; i < params.length; i++) {

            statement.setObject(i + 1, params[i]);
        }
    }
}