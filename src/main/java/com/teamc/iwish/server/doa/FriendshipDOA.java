/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.doa;
import com.teamc.iwish.server.DBConnection.QRunner;
import com.teamc.iwish.server.model.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 *
 * @author MGamal
 */
public class FriendshipDOA {
    
    private final QRunner  db = new QRunner();
    
    public User findUserByUsername(String username) throws SQLException {
        List<Map<String, Object>> results = db.query("""
            SELECT * FROM users
            WHERE LOWER(username) = LOWER(?)
            """, username);

        if (results.isEmpty()) return null;

        Map<String, Object> row = results.get(0);

        return new User(
            ((Number) row.get("id")).intValue(),
            (String) row.get("full_name"),
            (String) row.get("username"),
            (String) row.get("email"),
            (String) row.get("password_hash"),
            null,
            null
        );
    }

    public List<Map<String, Object>> searchUsersWithStatus(String query, int currentUserId) throws SQLException {
        return db.query("""
            SELECT u.id, u.username, u.full_name,
                   f.status AS friendship_status,
                   f.sender_id AS friendship_sender_id
            FROM users u
            LEFT JOIN friendships f
                   ON (f.sender_id = u.id AND f.receiver_id = ?)
                   OR (f.receiver_id = u.id AND f.sender_id = ?)
            WHERE u.id <> ?
              AND (LOWER(u.username) LIKE LOWER(?) OR LOWER(u.full_name) LIKE LOWER(?))
            """, currentUserId, currentUserId, currentUserId,
                 "%" + query + "%", "%" + query + "%");
    }

    public Map<String, Object> findPair(int userA, int userB) throws SQLException {
        List<Map<String, Object>> results = db.query("""
            SELECT * FROM friendships
            WHERE (sender_id = ? AND receiver_id = ?)
               OR (sender_id = ? AND receiver_id = ?)
            """, userA, userB, userB, userA);
        if (results.isEmpty()) return null;
        return results.get(0);
    }

    public int createRequest(int senderId, int receiverId, String status) throws SQLException {
        return db.update("""
            INSERT INTO friendships (sender_id, receiver_id, status)
            VALUES (?, ?, ?)
            """, senderId, receiverId, status);
    }

    public int reopenRequest(int friendshipId, int senderId, int receiverId, String status) throws SQLException {
        return db.update("""
            UPDATE friendships
            SET sender_id = ?, receiver_id = ?, status = ?, updated_at = now()
            WHERE id = ?
            """, senderId, receiverId, status, friendshipId);
    }

    public List<Map<String, Object>> findIncoming(int userId, String status) throws SQLException {
        return db.query("""
            SELECT f.id, f.sender_id, u.username AS sender_username, f.created_at
            FROM friendships f JOIN users u ON f.sender_id = u.id
            WHERE f.receiver_id = ? AND f.status = ?
            """, userId, status);
    }

    public int answer(int friendshipId, int receiverId, String newStatus, String requiredCurrentStatus) throws SQLException {
        return db.update("""
            UPDATE friendships
            SET status = ?, updated_at = now()
            WHERE id = ? AND receiver_id = ? AND status = ?
            """, newStatus, friendshipId, receiverId, requiredCurrentStatus);
    }

    public List<Map<String, Object>> findFriends(int userId, String status) throws SQLException {
        return db.query("""
            SELECT u.id, u.username, u.full_name
            FROM users u
            WHERE u.id IN (
                SELECT receiver_id FROM friendships
                WHERE sender_id = ? AND status = ?

                UNION

                SELECT sender_id FROM friendships
                WHERE receiver_id = ? AND status = ?
            )
            """, userId, status, userId, status);
    }
    
}
