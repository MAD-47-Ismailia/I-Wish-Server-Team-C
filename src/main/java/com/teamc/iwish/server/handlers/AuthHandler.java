/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.doa.UserDOA;
import com.teamc.iwish.server.dto.request.LoginRequest;
import com.teamc.iwish.server.dto.request.SignupRequest;
import com.teamc.iwish.server.dto.response.UserResponse;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.services.AuthService;
import com.teamc.iwish.server.router.RequestHandler;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;
/**
 *
 * @author youssefmohamed
 */
public class AuthHandler implements RequestHandler {
    
    private final AuthService authService;
    private final UserDOA doa = new UserDOA();
    
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final String SIGNUP_ROUTE = "/auth/signup";
    private final String LOGIN_ROUTE = "/auth/login";

    public AuthHandler(AuthService authService) {
        this.authService = authService;
    }
    
    @Override
    public void handle(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
       
        try {
            switch (path) {
                case SIGNUP_ROUTE:
                        if (!method.equals("POST")) {
                            methodNotAllowed(exchange);
                            return;
                        }

                        handleSignup(exchange);
                    break;
                    
                case LOGIN_ROUTE:
                    if (!method.equals("POST")) {
                        methodNotAllowed(exchange);
                        return;
                    }

                    handleLogin(exchange);
                    break;
                 case "/users":
                    if (!method.equals("GET")) {
                        methodNotAllowed(exchange);
                        return;
                    }

                    handleGetUsers(exchange);
                    break;

                default:
                    ResponseUtil.sendResponse(
                        "{\"error\":\"Endpoint not found\"}",
                        404,
                        exchange
                    );
            }
        } catch (SQLException ex) {
            ResponseUtil.sendResponse("{\"error\":\"Database error\"}", 500, exchange);
        }
    }   
    
    private void handleSignup(HttpExchange exchange) throws Exception {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        SignupRequest request = gson.fromJson(body, SignupRequest.class);

        authService.signup(request);

        ResponseUtil.sendResponse(
                "{\"message\":\"User registered successfully\"}",
                201,
                exchange
        );
    }
    
    private void handleLogin(HttpExchange exchange) throws Exception {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        LoginRequest request = gson.fromJson(body, LoginRequest.class);

        var user = authService.login(
                request.identifier,
                request.password
        );

        ResponseUtil.sendResponse(
                gson.toJson(Map.of(
                        "message", "Login successful",
                        "user", new UserResponse(
                                user.getId(),
                                user.getFullname(),
                                user.getUsername(),
                                user.getEmail()
                        )
                )),
                200,
                exchange
        );
    }
        
    private void handleGetUsers(HttpExchange exchange) throws Exception {

        ResponseUtil.sendResponse(
                gson.toJson(authService.getAllUsers()),
                200,
                exchange
        );
    }
    
    private void methodNotAllowed(HttpExchange exchange) throws Exception {

        ResponseUtil.sendResponse(
                "{\"error\":\"Method not allowed\"}",
                405,
                exchange
        );
    }
}
