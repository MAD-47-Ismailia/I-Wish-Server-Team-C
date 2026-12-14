/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.doa;

import com.teamc.iwish.server.database.QRunner;
import com.teamc.iwish.server.model.Conversation;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 * @author youssefmohamed
 */
public class ConversationDOA {
    
    private final QRunner db = new QRunner();

    public Conversation create(
            String type,
            String name,
            Integer createdBy,
            Integer wishOwnerId,
            Integer productId
    ) throws SQLException {

        String sql = """
            INSERT INTO conversations (
                type,
                name,
                created_by,
                wish_owner_id,
                product_id
            )
            VALUES (?, ?, ?, ?, ?)
            RETURNING id, type, name, created_by, created_at,
                      wish_owner_id, product_id
            """;

        List<Map<String, Object>> rows = db.query(
                sql,
                type,
                name,
                createdBy,
                wishOwnerId,
                productId
        );

        if (rows.isEmpty()) {
            return null;
        }

        return mapConversation(rows.get(0));
    }

    public Conversation findById(Integer id) throws SQLException {

        String sql = """
            SELECT id, type, name, created_by, created_at,
                   wish_owner_id, product_id
            FROM conversations
            WHERE id = ?
            """;

        List<Map<String, Object>> rows = db.query(sql, id);

        if (rows.isEmpty()) {
            return null;
        }

        return mapConversation(rows.get(0));
    }

    public Conversation findSecretByWishlistItem(
            Integer wishOwnerId,
            Integer productId
    ) throws SQLException {

        String sql = """
            SELECT id, type, name, created_by, created_at,
                   wish_owner_id, product_id
            FROM conversations
            WHERE type = 'SECRET'
              AND wish_owner_id = ?
              AND product_id = ?
            """;

        List<Map<String, Object>> rows = db.query(
                sql,
                wishOwnerId,
                productId
        );

        if (rows.isEmpty()) {
            return null;
        }

        return mapConversation(rows.get(0));
    }

    public List<Conversation> findByUserId(
            Integer userId
    ) throws SQLException {

        String sql = """
            SELECT c.id,
                   c.type,
                   CASE
                       WHEN c.type = 'SECRET' THEN COALESCE(
                           CONCAT(COALESCE(owner_u.full_name, owner_u.username), ' - ', p.name),
                           c.name
                       )
                       WHEN c.type = 'PRIVATE' THEN COALESCE(
                           (
                               SELECT COALESCE(other_u.full_name, other_u.username)
                               FROM conversation_members other_cm
                               INNER JOIN users other_u
                                   ON other_u.id = other_cm.user_id
                               WHERE other_cm.conversation_id = c.id
                                 AND other_cm.user_id <> ?
                                 AND other_cm.left_at IS NULL
                               LIMIT 1
                           ),
                           c.name
                       )
                       ELSE c.name
                   END AS name,
                   c.created_by,
                   c.created_at,
                   c.wish_owner_id,
                   c.product_id
            FROM conversations c
            INNER JOIN conversation_members cm
                ON c.id = cm.conversation_id
            LEFT JOIN users owner_u
                ON owner_u.id = c.wish_owner_id
            LEFT JOIN products p
                ON p.id = c.product_id
            WHERE cm.user_id = ?
              AND cm.left_at IS NULL
              AND (
                    c.type <> 'SECRET'
                    OR c.wish_owner_id <> ?
              )
            ORDER BY c.created_at DESC
            """;

        List<Map<String, Object>> rows = db.query(sql, userId, userId, userId);

        List<Conversation> conversations = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            conversations.add(mapConversation(row));
        }

        return conversations;
    }

    public boolean wishlistItemExists(
            Integer wishOwnerId,
            Integer productId
    ) throws SQLException {

        String sql = """
            SELECT 1
            FROM wishlist
            WHERE user_id = ?
              AND product_id = ?
            """;

        return !db.query(sql, wishOwnerId, productId).isEmpty();
    }

    private Conversation mapConversation(Map<String, Object> row) {

        return new Conversation(
                ((Number) row.get("id")).intValue(),
                (String) row.get("type"),
                (String) row.get("name"),
                ((Number) row.get("created_by")).intValue(),
                getOffsetDateTime(row.get("created_at")),
                row.get("wish_owner_id") == null
                        ? null
                        : ((Number) row.get("wish_owner_id")).intValue(),
                row.get("product_id") == null
                        ? null
                        : ((Number) row.get("product_id")).intValue()
        );
    }
    
    public Conversation createPrivate(
            Integer user1Id,
            Integer user2Id,
            Integer createdBy
    ) throws SQLException {

        validatePrivateUsers(user1Id, user2Id);

        int firstUserId = Math.min(user1Id, user2Id);
        int secondUserId = Math.max(user1Id, user2Id);

        String sql = """
            INSERT INTO conversations (
                type,
                created_by,
                private_user1_id,
                private_user2_id
            )
            VALUES ('PRIVATE', ?, ?, ?)
            RETURNING id, type, name, created_by, created_at,
                      wish_owner_id, product_id
            """;

        List<Map<String, Object>> rows = db.query(
                sql,
                createdBy,
                firstUserId,
                secondUserId
        );

        if (rows.isEmpty()) {
            return null;
        }

        return mapConversation(rows.get(0));
    }
    
    public Conversation findPrivateByUsers(
        Integer user1Id,
        Integer user2Id
    ) throws SQLException {

        validatePrivateUsers(user1Id, user2Id);

        int firstUserId = Math.min(user1Id, user2Id);
        int secondUserId = Math.max(user1Id, user2Id);

        String sql = """
            SELECT id, type, name, created_by, created_at,
                   wish_owner_id, product_id
            FROM conversations
            WHERE type = 'PRIVATE'
              AND private_user1_id = ?
              AND private_user2_id = ?
            """;

        List<Map<String, Object>> rows = db.query(
                sql,
                firstUserId,
                secondUserId
        );

        if (rows.isEmpty()) {
            return null;
        }

        return mapConversation(rows.get(0));
    }

    
    private void validatePrivateUsers(
        Integer user1Id,
        Integer user2Id
    ) {
        if (user1Id == null || user2Id == null) {
            throw new IllegalArgumentException(
                    "Both user IDs are required."
            );
        }

        if (user1Id <= 0 || user2Id <= 0) {
            throw new IllegalArgumentException(
                    "User IDs must be positive."
            );
        }

        if (user1Id.equals(user2Id)) {
            throw new IllegalArgumentException(
                    "A private conversation requires two different users."
            );
        }
    }
    private OffsetDateTime getOffsetDateTime(Object value) {

        if (value == null) {
            return null;
        }

        if (value instanceof OffsetDateTime dateTime) {
            return dateTime;
        }

        if (value instanceof Timestamp timestamp) {
            return timestamp.toInstant().atOffset(ZoneOffset.UTC);
        }

        throw new IllegalArgumentException(
                "Unsupported timestamp type: " + value.getClass().getName()
        );
    }
}