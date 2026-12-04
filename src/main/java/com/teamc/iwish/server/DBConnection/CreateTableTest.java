/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.teamc.iwish.server.DBConnection;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

/**
 *
 * @author MGamal
 */
public class CreateTableTest {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        try( Connection c = DatabaseConnection.getConnection();
                Statement s = c.createStatement()) {
        
        s.execute("Create Table IF NOT EXISTS  users (id serial primary KEY , name VARCHAR(50) , email VARCHAR(180))");
        System.out.println("users table created 1ST test");
        }catch(SQLException ex){
            System.out.println("Failed" + ex.getMessage());
            
        
        }
       
    }
    
}
