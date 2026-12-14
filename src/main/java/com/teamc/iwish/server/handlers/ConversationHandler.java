/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.dto.request.chat.CreatePrivateChatRequest;
import com.teamc.iwish.server.dto.request.chat.JoinSecretChatRequest;
import com.teamc.iwish.server.dto.request.chat.GetMessagesRequest;
import com.teamc.iwish.server.dto.request.chat.GetUserConversationsRequest;
import com.teamc.iwish.server.dto.request.chat.SendMessageRequest;
import com.teamc.iwish.server.model.Conversation;
import com.teamc.iwish.server.model.Message;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.router.RequestHandler;
import com.teamc.iwish.server.services.ConversationService;
import com.teamc.iwish.server.services.MessageService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 *
 * @author youssefmohamed
 */
public class ConversationHandler implements RequestHandler {
    
    private final ConversationService conversationService;
    private final MessageService messageService;

    public ConversationHandler(
            ConversationService conversationService,
            MessageService messageService
    ) {
        this.conversationService = conversationService;
        this.messageService = messageService;
    }

    @Override
    public void handle(HttpExchange exchange) throws Exception {

        String path = exchange.getRequestURI().getPath();

        try {
            switch (path) {

                case "/chats/secret/join":
                    handleJoinSecretChat(exchange);
                    break;

                case "/chats/private/create":
                    handleCreatePrivateChat(exchange);
                    break;

                case "/chats/conversations":
                    handleGetUserConversations(exchange);
                    break;

                case "/chats/messages":
                    handleGetMessages(exchange);
                    break;

                case "/chats/messages/send":
                    handleSendMessage(exchange);
                    break;

                default:
                    ResponseUtil.sendJson(
                            Map.of("error", "Chat endpoint not found."),
                            404,
                            exchange
                    );
                    break;
            }

        } catch (IllegalArgumentException e) {

            ResponseUtil.sendJson(
                    Map.of("error", e.getMessage()),
                    400,
                    exchange
            );

        } catch (SQLException e) {

            e.printStackTrace();

            ResponseUtil.sendJson(
                    Map.of("error", "Database operation failed."),
                    500,
                    exchange
            );
        }
    }

    private void handleJoinSecretChat(
            HttpExchange exchange
    ) throws Exception {

        JoinSecretChatRequest request =
                ResponseUtil.readBody(
                        exchange,
                        JoinSecretChatRequest.class
                );

        if (request == null
                || request.getWishOwnerId() == null
                || request.getProductId() == null
                || request.getUserId() == null) {

            throw new IllegalArgumentException(
                    "Wishlist owner ID, product ID, and user ID are required."
            );
        }

        Conversation conversation =
                conversationService.getOrCreateSecretChat(
                        request.getWishOwnerId(),
                        request.getProductId(),
                        request.getUserId()
                );

        ResponseUtil.sendJson(
                Map.of(
                        "message", "Joined secret chat successfully.",
                        "conversation", conversation
                ),
                200,
                exchange
        );
    }

    private void handleCreatePrivateChat(
            HttpExchange exchange
    ) throws Exception {

        CreatePrivateChatRequest request =
                ResponseUtil.readBody(
                        exchange,
                        CreatePrivateChatRequest.class
                );

        if (request == null
                || request.getUser1Id() == null
                || request.getUser2Id() == null
                || request.getCreatedBy() == null) {

            throw new IllegalArgumentException(
                    "Both participant IDs and the creator ID are required."
            );
        }

        Conversation conversation =
                conversationService.getOrCreatePrivateChat(
                        request.getUser1Id(),
                        request.getUser2Id(),
                        request.getCreatedBy()
                );

        ResponseUtil.sendJson(
                Map.of(
                        "message", "Private conversation retrieved successfully.",
                        "conversation", conversation
                ),
                200,
                exchange
        );
    }

    private void handleGetUserConversations(
            HttpExchange exchange
    ) throws Exception {

        GetUserConversationsRequest request =
                ResponseUtil.readBody(
                        exchange,
                        GetUserConversationsRequest.class
                );

        if (request == null || request.getUserId() == null) {
            throw new IllegalArgumentException(
                    "User ID is required."
            );
        }

        List<Conversation> conversations =
                conversationService.getUserConversations(
                        request.getUserId()
                );

        ResponseUtil.sendJson(
                Map.of(
                        "message", "Conversations retrieved successfully.",
                        "conversations", conversations
                ),
                200,
                exchange
        );
    }

    private void handleGetMessages(
            HttpExchange exchange
    ) throws Exception {

        GetMessagesRequest request =
                ResponseUtil.readBody(
                        exchange,
                        GetMessagesRequest.class
                );

        if (request == null
                || request.getConversationId() == null
                || request.getUserId() == null) {

            throw new IllegalArgumentException(
                    "Conversation ID and user ID are required."
            );
        }

        int limit = request.getLimit() == null
                ? 50 : request.getLimit();

        int offset = request.getOffset() == null
                ? 0 : request.getOffset();

        List<Message> messages = messageService.getMessages(
                request.getConversationId(),
                request.getUserId(),
                limit,
                offset
        );

        ResponseUtil.sendJson(
                Map.of(
                        "message", "Messages retrieved successfully.",
                        "messages", messages
                ),
                200,
                exchange
        );
    }

    private void handleSendMessage(
            HttpExchange exchange
    ) throws Exception {

        SendMessageRequest request =
                ResponseUtil.readBody(
                        exchange,
                        SendMessageRequest.class
                );

        if (request == null
                || request.getConversationId() == null
                || request.getUserId() == null
                || request.getContent() == null) {

            throw new IllegalArgumentException(
                    "Conversation ID, user ID, and content are required."
            );
        }

        Message message = messageService.sendMessage(
                request.getConversationId(),
                request.getUserId(),
                request.getContent()
        );

        ResponseUtil.sendJson(
                Map.of(
                        "message", "Message sent successfully.",
                        "data", message
                ),
                201,
                exchange
        );
    }
}