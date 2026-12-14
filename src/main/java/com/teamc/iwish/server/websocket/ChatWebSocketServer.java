/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.websocket;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.teamc.iwish.server.model.Message;
import com.teamc.iwish.server.services.ConversationService;
import com.teamc.iwish.server.services.MessageService;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 *
 * @author youssefmohamed
 */
public class ChatWebSocketServer extends WebSocketServer {

    private final ConversationService conversationService;
    private final MessageService messageService;
    private final Consumer<String> logger;

    private final Map<WebSocket, ClientSession> sessions =
            new ConcurrentHashMap<>();

    public ChatWebSocketServer(
            int port,
            Consumer<String> logger
    ) {
        super(new InetSocketAddress(port));

        this.conversationService = new ConversationService();
        this.messageService = new MessageService();
        this.logger = logger != null ? logger : System.out::println;
    }

    @Override
    public void onOpen(
            WebSocket connection,
            ClientHandshake handshake
    ) {
        logger.accept("WebSocket client connected: "
                + connection.getRemoteSocketAddress());
    }

    @Override
    public void onMessage(WebSocket connection, String message) {

        try {
            JsonObject request = JsonParser.parseString(message)
                    .getAsJsonObject();

            if (!request.has("type")) {
                sendError(connection, "Event type is required.");
                return;
            }

            String type = request.get("type").getAsString();

            switch (type) {
                case "JOIN" -> handleJoin(connection, request);
                case "MESSAGE" -> handleMessage(connection, request);
                default -> sendError(connection, "Unknown event type.");
            }

        } catch (Exception ex) {
            sendError(connection, "Invalid request.");
            logger.accept("WebSocket request error: " + ex.getMessage());
        }
    }

    private void handleJoin(
            WebSocket connection,
            JsonObject request
    ) throws SQLException {

        if (!request.has("conversationId") || !request.has("userId")) {
            sendError(connection,
                    "Conversation ID and user ID are required.");
            return;
        }

        int conversationId = request.get("conversationId").getAsInt();
        int userId = request.get("userId").getAsInt();

        conversationService.getConversation(conversationId, userId);

        sessions.put(
                connection,
                new ClientSession(conversationId, userId)
        );

        JsonObject response = new JsonObject();
        response.addProperty("type", "JOINED");
        response.addProperty("conversationId", conversationId);

        connection.send(response.toString());

        logger.accept(
                "User " + userId + " joined conversation " + conversationId
        );
    }

    private void handleMessage(
            WebSocket connection,
            JsonObject request
    ) throws SQLException {

        ClientSession session = sessions.get(connection);

        if (session == null) {
            sendError(connection,
                    "Join a conversation before sending messages.");
            return;
        }

        if (!request.has("content") || request.get("content").isJsonNull()) {
            sendError(connection, "Message content is required.");
            return;
        }

        String content = request.get("content").getAsString();

        Message savedMessage = messageService.sendMessage(
                session.conversationId(),
                session.userId(),
                content
        );

        broadcastMessage(session.conversationId(), savedMessage);
    }

    private void broadcastMessage(
            Integer conversationId,
            Message message
    ) {

        JsonObject messageJson = new JsonObject();
        messageJson.addProperty("id", message.getId());
        messageJson.addProperty("conversationId", message.getConversationId());
        messageJson.addProperty("senderId", message.getSenderId());
        messageJson.addProperty("content", message.getContent());

        if (message.getCreatedAt() != null) {
            messageJson.addProperty(
                    "createdAt",
                    message.getCreatedAt().toString()
            );
        } else {
            messageJson.add("createdAt", com.google.gson.JsonNull.INSTANCE);
        }

        JsonObject response = new JsonObject();
        response.addProperty("type", "NEW_MESSAGE");
        response.add("message", messageJson);

        String json = response.toString();

        for (Map.Entry<WebSocket, ClientSession> entry
                : sessions.entrySet()) {

            WebSocket connection = entry.getKey();
            ClientSession session = entry.getValue();

            if (session.conversationId().equals(conversationId)
                    && connection.isOpen()) {
                connection.send(json);
            }
        }
    }

    private void sendError(WebSocket connection, String message) {

        if (connection == null || !connection.isOpen()) {
            return;
        }

        JsonObject response = new JsonObject();
        response.addProperty("type", "ERROR");
        response.addProperty("message", message);

        connection.send(response.toString());
    }

    @Override
    public void onClose(
            WebSocket connection,
            int code,
            String reason,
            boolean remote
    ) {
        ClientSession session = sessions.remove(connection);

        if (session != null) {
            logger.accept(
                    "User " + session.userId()
                    + " disconnected from conversation "
                    + session.conversationId()
            );
        }
    }

    @Override
    public void onError(WebSocket connection, Exception ex) {
        logger.accept("WebSocket error: " + ex.getMessage());
    }

    @Override
    public void onStart() {
        logger.accept("WebSocket server started on port: "
                + getPort());
    }

    private record ClientSession(
            Integer conversationId,
            Integer userId
    ) {
    }
}