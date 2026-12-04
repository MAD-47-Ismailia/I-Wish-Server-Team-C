package com.teamc.iwish.server.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Simple Db test with looping inside the response of the query while printing the answers 
public class DbQueryTst {
    public static void main(String[] args) {
        String query = "SELECT current_database() AS db, current_user AS usr, "
                   + "version() AS ver, now() AS server_time";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                System.out.println("Database: " + rs.getString("db"));
                System.out.println("User: " + rs.getString("usr"));
                System.out.println("Server time: " + rs.getString("server_time"));
                System.out.println("Version: " + rs.getString("ver"));
            }

        } catch (SQLException ex) {
            System.out.println("Query failed: " + ex.getMessage());
        }
    }
}