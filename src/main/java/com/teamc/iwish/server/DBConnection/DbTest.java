package com.teamc.iwish.server.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;

public class DbTest {

    public static void main(String args[]) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            System.out.println("DbTest running well الحمدلله");
            System.out.println("Database " + connection.getCatalog());
            System.out.println("Username " + connection.getMetaData().getUserName());
        } catch (SQLException ex) {

            System.out.println("DbTest not running keep digging الحمد لله" + ex.getMessage());


        }
    }


}
