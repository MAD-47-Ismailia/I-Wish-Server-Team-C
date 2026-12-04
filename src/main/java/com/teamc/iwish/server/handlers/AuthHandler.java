/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.dto.request.LoginRequest;
import com.teamc.iwish.server.dto.request.SignupRequest;
import java.io.IOException;

import com.teamc.iwish.server.models.User;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.services.AuthService;
import com.teamc.iwish.server.router.RequestHandler;
import java.sql.SQLException;
import java.util.Map;
/**
 *
 * @author youssefmohamed
 */
public class AuthHandler implements RequestHandler {
    
    private static final int SUCCESS_CREATED = 201;
    private static final int SUCCESS_OK = 200;
    private static final int BAD_REQUEST = 400;
    private static final int NOT_FOUND = 404;
    private static final int METHOD_NOT_ALLOWED = 405;
    private static final int CONFLICT = 409;
    private static final int INTERNAL_SERVER_ERROR = 500;

    private static final String LOGIN_PATH = "/auth/login";
        private static final String SIGNUP_PATH = "/auth/signup";

    private static final String DUPLICATE_KEY_ERROR = "23505";

    private final AuthService authService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public AuthHandler(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        
        if(!isPostRequest(exchange)) {
            exchange.getResponseHeaders().set("Allow", "POST");
        }
        
        String path = exchange.getRequestURI().getPath();
        
        try {
            switch(path) {
                case LOGIN_PATH: 
                    handleLogin(exchange);
                    break;
                case SIGNUP_PATH:
                    handleSignup(exchange);
                    break;
                default: 
                    sendMessage(exchange, "Route not found.", NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            sendMessage(exchange, e.getMessage(), BAD_REQUEST);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            sendMessage(exchange, "Invalid JSON request.", BAD_REQUEST);
        } catch (SQLException exception) {
            handleDatabaseError(exchange, exception);
        }
    }
    
    private void handleLogin(HttpExchange exchange) 
            throws IOException, SQLException {
        LoginRequest request = readRequest(exchange, LoginRequest.class);
        
        User user = authService.login(request.identifier, request.password);
        
        sendUserResponse(
                exchange,
                "Login Success.",
                user,
                SUCCESS_OK
        );
    }
    
    private void handleSignup(HttpExchange exchange) 
            throws IOException, SQLException {
        
        SignupRequest request = readRequest(exchange, SignupRequest.class);
        
        User user = authService.signup(request);
        
        sendUserResponse(
            exchange,
            "Signup Success",
            user,
            SUCCESS_OK
            );
    }
    
    private void sendUserResponse(
            HttpExchange exchange,
            String message,
            User user,
            int statusCode
    ) throws IOException {

        Map<String, Object> response = Map.of(
                "message", message,
                "user", createUserResponse(user)
        );

        sendJsonResponse(exchange, response, statusCode);
    }
    
    private Map<String, Object> createUserResponse(User user) {

        return Map.of(
                "id", user.getId(),
                "fullname", user.getFullname(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "createdAt", user.getCreatedAt().toString(),
                "updatedAt", user.getUpdatedAt().toString()
        );
    }
    
    private void sendMessage(
            HttpExchange exchange,
            String message,
            int statusCode
    ) throws IOException {

        sendJsonResponse(
                exchange,
                Map.of("message", message),
                statusCode
        );
    }
    
    private void sendJsonResponse(
            HttpExchange exchange,
            Map<String, Object> response,
            int statusCode
    ) throws IOException {

        ResponseUtil.sendResponse(
                objectMapper.writeValueAsString(response),
                statusCode,
                exchange
        );
    }
    
        private void handleDatabaseError(
            HttpExchange exchange,
            SQLException exception
    ) throws IOException {

        if (DUPLICATE_KEY_ERROR.equals(exception.getSQLState())) {
            sendMessage(
                    exchange,
                    "Username or email already exists.",
                    CONFLICT
            );
            return;
        }

        System.err.println("Database error: " + exception.getMessage());

        sendMessage(
                exchange,
                "Internal server error.",
                INTERNAL_SERVER_ERROR
        );
    }
    
    private <T>T readRequest(HttpExchange exchange, Class<T> requestType) 
            throws IOException {
        return objectMapper.readValue(
                exchange.getRequestBody(),
                requestType
        );
    }
    
    private boolean isPostRequest(HttpExchange exchange) {
        return "POST".equalsIgnoreCase(exchange.getRequestMethod());
    }
}
