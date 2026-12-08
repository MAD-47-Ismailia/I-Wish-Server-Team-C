/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.DBConnection;
import com.teamc.iwish.server.doa.ProductDOA;
import com.teamc.iwish.server.doa.WishListDOA;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;


/**
 *
 * @author MGamal
 */
public class QRunnerTest {
    
    public static void main(String[] args)throws Exception {
    
//        QRunner db = new QRunner();
//        
//        try {
//        int rows=db.update("insert into users (name ,email) Values (? , ?) " , "jim02" , "jim02@iwish.com");
//        
//        System.out.println("ROWS inserted " + rows);
//        System.out.println(db.query("Select * FROM users"));
//        
//        } catch (SQLException ex){
//        System.out.println("Update Failed " + ex.getMessage());
//        }
    
//           QRunner db = new QRunner();
//            db.execute("ALTER TABLE users RENAME COLUMN name TO full_name");
//             db.execute("ALTER TABLE users ADD COLUMN username VARCHAR(50)");
//              System.out.println(db.query("SELECT * FROM wishlist"));
//              System.out.println(db.query("SELECT id, full_name FROM users"));
//              System.out.println(db.query("SELECT id, name FROM products"));

//        db.execute(Files.readString(Path.of("database.sql")));
//        System.out.println("database.sql done");
//
//        db.execute(Files.readString(Path.of("seed.sql")));  // for seeding database anytime
//        System.out.println("seed.sql done");
//
//        System.out.println(db.query("SELECT * FROM users"));
//        System.out.println(db.query("SELECT * FROM products"));
//            System.out.println(new ProductDOA().findAll());


             System.out.println(new WishListDOA().findWLBYId(6));
            

    }
    
    
    
}
