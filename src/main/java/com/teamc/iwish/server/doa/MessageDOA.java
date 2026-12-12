/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.doa;

import com.teamc.iwish.server.DBConnection.QRunner;
import com.teamc.iwish.server.model.Message;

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
public class MessageDOA {
    
    private final QRunner db = new QRunner();

    public Message create(
            Integer conversationId,
            Integer senderId,
            String content
    ) throws SQLException {

        String sql = """
            INSERT INTO messages (
                conversation_id,
                sender_id,
                content
            )
            VALUES (?, ?, ?)
            RETURNING id, conversation_id, sender_id,
                      content, created_at
            """;

        List<Map<String, Object>> rows = db.query(
                sql,
                conversationId,
                senderId,
                content
        );

        if (rows.isEmpty()) {
            return null;
        }

        return mapMessage(rows.get(0));
    }

    public List<Message> findByConversationId(
            Integer conversationId,
            int limit,
            int offset
    ) throws SQLException {

        if (limit <= 0 || offset < 0) {
            throw new IllegalArgumentException(
                    "Limit must be positive and offset cannot be negative."
            );
        }

        String sql = """
            SELECT id, conversation_id, sender_id,
                   content, created_at
            FROM messages
            WHERE conversation_id = ?
            ORDER BY created_at DESC, id DESC
            LIMIT ? OFFSET ?
            """;

        List<Map<String, Object>> rows = db.query(
                sql,
                conversationId,
                limit,
                offset
        );

        List<Message> messages = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            messages.add(mapMessage(row));
        }

        return messages;
    }

    private Message mapMessage(Map<String, Object> row) {

        return new Message(
                ((Number) row.get("id")).intValue(),
                ((Number) row.get("conversation_id")).intValue(),
                ((Number) row.get("sender_id")).intValue(),
                (String) row.get("content"),
                getOffsetDateTime(row.get("created_at"))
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