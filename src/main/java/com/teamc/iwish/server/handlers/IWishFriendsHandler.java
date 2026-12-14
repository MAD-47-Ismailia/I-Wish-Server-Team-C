/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.router.RequestHandler;
import com.teamc.iwish.server.doa.FriendshipDOA;
import com.teamc.iwish.server.model.User;
import com.teamc.iwish.server.response.ResponseUtil;
import java.util.Map;

/**
 *
 * @author MGamal
 */
public class IWishFriendsHandler implements RequestHandler {
    
  
    private final FriendshipDOA doa = new FriendshipDOA();

    @Override
    public void handle(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        switch (method) {
            case "POST":
                switch (path) {
                    case "/friends/requests":
                        sendFriendRequest(exchange);
                        break;
                    default:
                        ResponseUtil.sendError(405, "Method not allowed", exchange);
                }
                break;
            case "GET":
                switch (path) {
                    case "/friends/requests":
                        listIncoming(exchange);
                        break;
                    case "/friends":
                        listFriends(exchange);
                        break;
                    case "/friends/wishes":
                         listFreshWishes(exchange);
                         break;
                    case "/friends/search":
                        searchUsers(exchange);
                        break;
                    default:
                        ResponseUtil.sendError(405, "Method not allowed", exchange);
                }
                break;
            case "PUT":
                switch (path) {
                    case "/friends/requests":
                        answerRequest(exchange);
                        break;
                    default:
                        ResponseUtil.sendError(405, "Method not allowed", exchange);
                }
                break;
                
            case "DELETE":
                switch (path) {
                    case "/friends":
                        removeFriend(exchange);
                        break;
                   case "/friends/requests":
                        cancelRequest(exchange);
                        break;     
                    default:
                        ResponseUtil.sendError(405, "Method not allowed", exchange);
                }
                break;
            default:
                ResponseUtil.sendError(405, "Method not allowed", exchange);
        }
    }

    private int asInt(Object value) {
        return ((Number) value).intValue();
    }

    private void sendFriendRequest(HttpExchange exchange) throws Exception {
        Map body = ResponseUtil.readBody(exchange, Map.class);
        int senderId = asInt(body.get("userId"));
        String friendUsername = (String) body.get("friendUsername");

        User receiver = doa.findUserByUsername(friendUsername);
        if (receiver == null) {
            ResponseUtil.sendError(404, "Unknown username: " + friendUsername, exchange);
            return;
        }
        int receiverId = receiver.getId();

        if (senderId == receiverId) {
            ResponseUtil.sendError(400, "You cannot add yourself", exchange);
            return;
        }

        Map<String, Object> existing = doa.findPair(senderId, receiverId);
        if (existing == null) {
            doa.createRequest(senderId, receiverId, "pending");
        } else {
            String status = (String) existing.get("status");
            if (status.equals("pending") || status.equals("accepted")) {
                ResponseUtil.sendError(409, "Already " + status, exchange);
                return;
            }
            int friendshipId = asInt(existing.get("id"));
            doa.reopenRequest(friendshipId, senderId, receiverId, "pending");
        }
        ResponseUtil.sendJson(Map.of("status", "pending"), 201, exchange);
    }

    private void listIncoming(HttpExchange exchange) throws Exception {
        String query = exchange.getRequestURI().getQuery();
        if (query == null || !query.startsWith("userId=")) {
            ResponseUtil.sendError(400, "userId is required", exchange);
            return;
        }
        int userId = Integer.parseInt(query.replace("userId=", ""));
        ResponseUtil.sendJson(doa.findIncoming(userId, "pending"), 200, exchange);
    }

    private void answerRequest(HttpExchange exchange) throws Exception {
        Map body = ResponseUtil.readBody(exchange, Map.class);
        int friendshipId = asInt(body.get("friendshipId"));
        int receiverId = asInt(body.get("userId"));
        String decision = (String) body.get("decision");

        int rows = doa.answer(friendshipId, receiverId, decision, "pending");
        if (rows == 0) {
            ResponseUtil.sendError(409, "Request not found, already answered, or you are not the receiver", exchange);
            return;
        }
        ResponseUtil.sendJson(Map.of("status", decision), 200, exchange);
    }

    private void listFriends(HttpExchange exchange) throws Exception {
        String query = exchange.getRequestURI().getQuery();
        if (query == null || !query.startsWith("userId=")) {
            ResponseUtil.sendError(400, "userId is required", exchange);
            return;
        }
        int userId = Integer.parseInt(query.replace("userId=", ""));
        ResponseUtil.sendJson(doa.findFriends(userId, "accepted"), 200, exchange);
    }

    private void listFreshWishes(HttpExchange exchange) throws Exception {
         String query = exchange.getRequestURI().getQuery();
         if (query == null || !query.startsWith("userId=")) {
             ResponseUtil.sendError(400, "userId is required", exchange);
             return;
    }
         int userId = Integer.parseInt(query.replace("userId=", ""));
         ResponseUtil.sendJson(doa.findFreshWishes(userId), 200, exchange);
}

    private void searchUsers(HttpExchange exchange) throws Exception {
        String rawQuery = exchange.getRequestURI().getQuery();
        if (rawQuery == null || !rawQuery.contains("userId=")) {
            ResponseUtil.sendError(400, "userId is required", exchange);
            return;
        }
        String[] parts = rawQuery.split("&");
        int userId = 0;
        String q = "";
        for (String part : parts) {
            if (part.startsWith("userId=")) userId = Integer.parseInt(part.replace("userId=", ""));
            if (part.startsWith("q=")) q = part.replace("q=", "");
        }
        ResponseUtil.sendJson(doa.searchUsersWithStatus(q, userId), 200, exchange);
    }
    
        private void removeFriend(HttpExchange exchange) throws Exception {
        String rawQuery = exchange.getRequestURI().getQuery();
        if (rawQuery == null || !rawQuery.contains("userId=") || !rawQuery.contains("friendId=")) {
            ResponseUtil.sendError(400, "userId and friendId are required", exchange);
            return;
        }
        int userId = 0;
        int friendId = 0;
        for (String part : rawQuery.split("&")) {
            if (part.startsWith("userId=")) userId = Integer.parseInt(part.replace("userId=", ""));
            if (part.startsWith("friendId=")) friendId = Integer.parseInt(part.replace("friendId=", ""));
        }

        int rows = doa.endFriendship(userId, friendId, "accepted", "idele");
        if (rows == 0) {
            ResponseUtil.sendError(404, "You are not friends with this user", exchange);
            return;
        }
        ResponseUtil.sendJson(Map.of("status", "idele"), 200, exchange);
    }
        
            private void cancelRequest(HttpExchange exchange) throws Exception {
        String rawQuery = exchange.getRequestURI().getQuery();
        if (rawQuery == null || !rawQuery.contains("userId=") || !rawQuery.contains("friendId=")) {
            ResponseUtil.sendError(400, "userId and friendId are required", exchange);
            return;
        }
        int userId = 0;
        int friendId = 0;
        for (String part : rawQuery.split("&")) {
            if (part.startsWith("userId=")) userId = Integer.parseInt(part.replace("userId=", ""));
            if (part.startsWith("friendId=")) friendId = Integer.parseInt(part.replace("friendId=", ""));
        }

        int rows = doa.cancelRequest(userId, friendId, "pending", "idele");
        if (rows == 0) {
            ResponseUtil.sendError(404, "No pending request from you to this user", exchange);
            return;
        }
        ResponseUtil.sendJson(Map.of("status", "idele"), 200, exchange);
    }
    
    
}