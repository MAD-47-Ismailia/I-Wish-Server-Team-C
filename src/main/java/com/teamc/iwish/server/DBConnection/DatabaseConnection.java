/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.DBConnection;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author DAR_MR
 */
public class DatabaseConnection {

    private static final String URL =
        "jdbc:postgresql://ep-flat-water-bj7vj96j-pooler.c-3.eu-west-2.aws.neon.tech/neondb?sslmode=require&channel_binding=require";

    private static final String USER = "neondb_owner";

    private static final String PASSWORD = "npg_iQk0lAPatm9N";

    public static Connection getConnection() throws SQLException {

        if (USER == null || PASSWORD == null) {
            throw new IllegalStateException(
                "Database credentials are not configured."
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}