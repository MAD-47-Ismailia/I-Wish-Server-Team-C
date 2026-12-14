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
    
    public int addPTWLById(int userId, int productId ) throws SQLException {
            return db.update("INSERT INTO wishlist (user_id, product_id) VALUES (?, ?)", userId, productId);
}
    
//    public  List<Map<String , Object >> findWLBYId (int userId) throws SQLException {
//            return db.query( 
//                    "select p.id , p.name , p.description ,  p.price " +
//                     "from wishlist w " +
//                     "join products p On w.product_id = p.id " +
//                     "WHERE w.user_id = ?", userId);
//            
//    }   
    
    // after contribution 
        public List<Map<String, Object>> findWLBYId(int userId) throws SQLException {
        return db.query(
            "SELECT p.id, p.name, p.description, p.price, p.image_url, " +
            "       COALESCE((SELECT SUM(c.amount) FROM contribution c " +
            "                 WHERE c.wish_owner_id = w.user_id " +
            "                   AND c.product_id = w.product_id), 0) AS raised " +
            "FROM wishlist w " +
            "JOIN products p ON w.product_id = p.id " +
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
    
    public double raisedFor(int userId, int productId) throws SQLException {
    List<Map<String, Object>> rows = db.query(
        "SELECT COALESCE(SUM(amount), 0) AS raised FROM contribution " +
        "WHERE wish_owner_id = ? AND product_id = ?", userId, productId);
    return ((Number) rows.get(0).get("raised")).doubleValue();
}

    public int removeFromWishlist(int userId, int productId) throws SQLException {
        return db.update("DELETE FROM wishlist WHERE user_id = ? AND product_id = ?",
                     userId, productId);
}
    
    
}
    

