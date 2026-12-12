/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.services;

import com.teamc.iwish.server.doa.ConversationDOA;
import com.teamc.iwish.server.doa.ConversationMemberDOA;
import com.teamc.iwish.server.model.Conversation;

import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author youssefmohamed
 */
public class ConversationService {
    private final ConversationDOA conversationDOA;
    private final ConversationMemberDOA memberDOA;

    public ConversationService() {
        this.conversationDOA = new ConversationDOA();
        this.memberDOA = new ConversationMemberDOA();
    }

    public Conversation getConversation(Integer conversationId, Integer userId)
            throws SQLException {

        validateIds(conversationId, userId);
        Conversation conversation = conversationDOA.findById(conversationId);

        if (conversation == null) {
            throw new IllegalArgumentException(
                    "Conversation does not exist."
            );
        }

        validateAccess(conversation, userId);

        return conversation;
    }

    public List<Conversation> getUserConversations(Integer userId)
            throws SQLException {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return conversationDOA.findByUserId(userId);
    }

    public void leaveConversation(
            Integer conversationId,
            Integer userId
    ) throws SQLException {

        validateIds(conversationId, userId);
        Conversation conversation = conversationDOA.findById(conversationId);

        if (conversation == null) {
            throw new IllegalArgumentException(
                    "Conversation does not exist."
            );
        }

        validateAccess(conversation, userId);

        memberDOA.leaveConversation(conversationId, userId);
    }

    private void validateAccess(Conversation conversation, Integer userId)
            throws SQLException {

        if ("SECRET".equals(conversation.getType())
                && userId.equals(conversation.getWishOwnerId())) {

            throw new IllegalArgumentException(
                    "You cannot access this secret conversation."
            );
        }
        if (!memberDOA.isActiveMember(
                conversation.getId(),
                userId
        )) {
            throw new IllegalArgumentException(
                    "You are not an active member of this conversation."
            );
        }
    }

    private void validateIds(Integer conversationId, Integer userId) {
        if (conversationId == null || conversationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid conversation ID."
            );
        }

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }
    }
    
    
    public Conversation getOrCreateSecretChat(
            Integer wishOwnerId,
            Integer productId,
            Integer userId
    ) throws SQLException {
        validateIds(wishOwnerId, productId, userId);
        if (wishOwnerId.equals(userId)) {
            throw new IllegalArgumentException(
                    "You cannot join your own secret chat."
            );
        }

        if (!conversationDOA.wishlistItemExists(
                wishOwnerId,
                productId
        )) {
            throw new IllegalArgumentException(
                    "Wishlist item does not exist."
            );
        }

        Conversation conversation = conversationDOA.findSecretByWishlistItem(
                        wishOwnerId,
                        productId
                );

        if (conversation == null) {
            try {
                conversation = conversationDOA.create(
                        "SECRET",
                        null,
                        userId,
                        wishOwnerId,
                        productId
                );
            } catch (SQLException e) {
                if (!"23505".equals(e.getSQLState())) {
                    throw e;
                }
                conversation =
                        conversationDOA.findSecretByWishlistItem(
                                wishOwnerId,
                                productId
                        );
            }
        }
        if (conversation == null) {
            throw new SQLException(
                    "Could not create or retrieve the secret chat."
            );
        }
        memberDOA.addMember(conversation.getId(), userId);
        return conversation;
    }
    
    public Conversation getOrCreatePrivateChat(
        Integer user1Id,
        Integer user2Id,
        Integer createdBy
    ) throws SQLException {

        validatePrivateChatIds(user1Id, user2Id, createdBy);
        if (!createdBy.equals(user1Id) && !createdBy.equals(user2Id)) {
            throw new IllegalArgumentException(
                    "The creator must be one of the conversation participants."
            );
        }

        Conversation conversation = conversationDOA.findPrivateByUsers(user1Id, user2Id);

        if (conversation != null) {
            return conversation;
        }

        try {
            conversation = conversationDOA.createPrivate(
                    user1Id,
                    user2Id,
                    createdBy
            );
            if (conversation == null) {
                throw new SQLException(
                        "Could not create the private conversation."
                );
            }

            memberDOA.addMember(conversation.getId(), user1Id);
            memberDOA.addMember(conversation.getId(), user2Id);

            return conversation;
        } catch (SQLException e) {
            if (!"23505".equals(e.getSQLState())) {
                throw e;
            }

            conversation = conversationDOA.findPrivateByUsers(
                    user1Id,
                    user2Id
            );
            if (conversation == null) {
                throw e;
            }
            return conversation;
        }
    }
    
    private void validatePrivateChatIds(
        Integer user1Id,
        Integer user2Id,
        Integer createdBy
    ) {
        if (user1Id == null || user1Id <= 0
                || user2Id == null || user2Id <= 0
                || createdBy == null || createdBy <= 0) {

            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        if (user1Id.equals(user2Id)) {
            throw new IllegalArgumentException(
                    "A private conversation requires two different users."
            );
        }
    }

    private void validateIds(
            Integer wishOwnerId,
            Integer productId,
            Integer userId
    ) {

        if (wishOwnerId == null || wishOwnerId <= 0
                || productId == null || productId <= 0
                || userId == null || userId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid wishlist or user ID."
            );
        }
    }

}