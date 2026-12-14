/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.doa;

import com.teamc.iwish.server.DBConnection.QRunner;
import com.teamc.iwish.server.model.ConversationMember;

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
public class ConversationMemberDOA {

    private final QRunner db = new QRunner();

    public void addMember(
            Integer conversationId,
            Integer userId
    ) throws SQLException {

        String sql = """
            INSERT INTO conversation_members (
                conversation_id,
                user_id
            )
            VALUES (?, ?)
            ON CONFLICT (conversation_id, user_id)
            DO UPDATE SET
                joined_at = CURRENT_TIMESTAMP,
                left_at = NULL
            """;

        db.update(sql, conversationId, userId);
    }

    public boolean isActiveMember(
            Integer conversationId,
            Integer userId
    ) throws SQLException {

        String sql = """
            SELECT 1
            FROM conversation_members
            WHERE conversation_id = ?
              AND user_id = ?
              AND left_at IS NULL
            """;

        return !db.query(sql, conversationId, userId).isEmpty();
    }

    public List<ConversationMember> findActiveMembers(
            Integer conversationId
    ) throws SQLException {

        String sql = """
            SELECT conversation_id, user_id, joined_at, left_at
            FROM conversation_members
            WHERE conversation_id = ?
              AND left_at IS NULL
            ORDER BY joined_at DESC
            """;

        List<Map<String, Object>> rows = db.query(sql, conversationId);

        List<ConversationMember> members = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            members.add(mapMember(row));
        }

        return members;
    }

    public void leaveConversation(
            Integer conversationId,
            Integer userId
    ) throws SQLException {

        String sql = """
            UPDATE conversation_members
            SET left_at = CURRENT_TIMESTAMP
            WHERE conversation_id = ?
              AND user_id = ?
              AND left_at IS NULL
            """;

        db.update(sql, conversationId, userId);
    }

    private ConversationMember mapMember(Map<String, Object> row) {

        return new ConversationMember(
                ((Number) row.get("conversation_id")).intValue(),
                ((Number) row.get("user_id")).intValue(),
                getOffsetDateTime(row.get("joined_at")),
                getOffsetDateTime(row.get("left_at"))
        );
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