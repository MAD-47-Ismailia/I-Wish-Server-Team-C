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
 * @author DAR_MR
 */
public class NotificationDOA {

    private final QRunner db = new QRunner();

    // completed = مجموع مساهمات الـ wishlist item ده >= سعر المنتج
    public boolean isItemCompleted(int wishOwnerId, int productId) throws SQLException {
        String sql = """
            SELECT 1
            FROM products p
            WHERE p.id = ?
              AND (SELECT COALESCE(SUM(c.amount), 0)
                   FROM contribution c
                   WHERE c.wish_owner_id = ?
                     AND c.product_id = p.id) >= p.price
            """;
        return !db.query(sql, productId, wishOwnerId).isEmpty();
    }

    // notification لكل contribution (من غير تكرار لو اتنادى عليها مرتين)
    public int notifyContributors(int wishOwnerId, int productId) throws SQLException {
        String sql = """
            INSERT INTO notification (user_id, contribution_id, message)
            SELECT c.contributer_id,
                   c.id,
                   'The item "' || p.name || '" has been completed. Thank you for your contribution!'
            FROM contribution c
            JOIN products p ON p.id = c.product_id
            WHERE c.wish_owner_id = ?
              AND c.product_id = ?
              AND NOT EXISTS (SELECT 1 FROM notification n
                              WHERE n.contribution_id = c.id)
            """;
        return db.update(sql, wishOwnerId, productId);
    }

    public List<Map<String, Object>> findByUserId(int userId) throws SQLException {
        String sql = """
            SELECT id, user_id, contribution_id, message
            FROM notification
            WHERE user_id = ?
            ORDER BY id DESC
            """;
        return db.query(sql, userId);
    }
}