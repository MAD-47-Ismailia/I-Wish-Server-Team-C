/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.doa;

import com.teamc.iwish.server.DBConnection.QRunner;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 *
 * @author MGamal
 */
public class WishListDOA {
    
    private final QRunner db = new QRunner();
    
    public List<Map<String,Object>> finalAll() throws SQLException {
     
//        return db.query("Select * from wishlist");
        return db.query(
        "SELECT w.user_id, u.full_name, w.product_id, p.name AS product_name " +
        "FROM wishlist w " +
        "JOIN users u ON w.user_id = u.id " +
        "JOIN products p ON w.product_id = p.id"
    );
        }
    
    public int addPTWLById(int userId, int productId) throws SQLException {
            return db.update("INSERT INTO wishlist (user_id, product_id) VALUES (?, ?)", userId, productId);
}
    
    public  List<Map<String , Object >> findWLBYId (int userId) throws SQLException {
            return db.query( 
                    "select p.id , p.name , p.description ,  p.price " +
                     "from wishlist w " +
                     "join products p On w.product_id = p.id " +
                     "WHERE w.user_id = ?", userId);
            
    }   
    
    public List<Map<String,Object>> findWLByUn(String username) throws SQLException {
    return db.query(
        "SELECT p.id, p.name, p.description, p.price " +
        "FROM wishlist w " +
        "JOIN users u ON w.user_id = u.id " +
        "JOIN products p ON w.product_id = p.id " +
        "WHERE u.username = ?", username);
}
    public boolean userExists(int userId) throws SQLException {
       return !db.query("SELECT id FROM users WHERE id = ?", userId).isEmpty();
}

    public boolean productExists(int productId) throws SQLException {
        return !db.query("SELECT id FROM products WHERE id = ?", productId).isEmpty();
}

    public boolean isInWishlist(int userId, int productId) throws SQLException {
        return !db.query(
                "SELECT 1 FROM wishlist WHERE user_id = ? AND product_id = ?",
                userId, productId).isEmpty();
    }
    
    
}
    

