/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.services;

import com.teamc.iwish.server.doa.ConversationDOA;
import com.teamc.iwish.server.doa.ConversationMemberDOA;
import com.teamc.iwish.server.doa.MessageDOA;
import com.teamc.iwish.server.model.Conversation;
import com.teamc.iwish.server.model.Message;

import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author youssefmohamed
 */
public class MessageService {

    private final ConversationDOA conversationDOA;
    private final ConversationMemberDOA memberDOA;
    private final MessageDOA messageDOA;

    public MessageService() {
        this.conversationDOA = new ConversationDOA();
        this.memberDOA = new ConversationMemberDOA();
        this.messageDOA = new MessageDOA();
    }

    public Message sendMessage(
            Integer conversationId,
            Integer senderId,
            String content
    ) throws SQLException {

        validateMessageContent(content);

        Conversation conversation = conversationDOA.findById(conversationId);

        if (conversation == null) {
            throw new IllegalArgumentException(
                    "Conversation does not exist."
            );
        }

        validateConversationAccess(conversation, senderId);

        return messageDOA.create(
                conversationId,
                senderId,
                content.trim()
        );
    }

    public List<Message> getMessages(
            Integer conversationId,
            Integer userId,
            int limit,
            int offset
    ) throws SQLException {

        Conversation conversation = conversationDOA.findById(conversationId);

        if (conversation == null) {
            throw new IllegalArgumentException(
                    "Conversation does not exist."
            );
        }

        validateConversationAccess(conversation, userId);

        return messageDOA.findByConversationId(
                conversationId,
                limit,
                offset
        );
    }

    private void validateConversationAccess(
            Conversation conversation,
            Integer userId
    ) throws SQLException {

        if ("SECRET".equals(conversation.getType())
                && conversation.getWishOwnerId().equals(userId)) {

            throw new IllegalArgumentException(
                    "The wishlist owner cannot access this secret chat."
            );
        }

        if (!memberDOA.isActiveMember(conversation.getId(), userId)) {
            throw new IllegalArgumentException(
                    "You are not an active member of this conversation."
            );
        }
    }

    private void validateMessageContent(String content) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "Message content cannot be empty."
            );
        }

        if (content.length() > 5000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 5000 characters."
            );
        }
    }
}