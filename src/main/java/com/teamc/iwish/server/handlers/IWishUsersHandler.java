package com.teamc.iwish.server.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.doa.UserDOA;
import com.teamc.iwish.server.model.User;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.router.RequestHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class IWishUsersHandler implements RequestHandler {
    private final UserDOA doa = new UserDOA();
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            switch (exchange.getRequestMethod()) {
                case "GET":
                    ResponseUtil.sendResponse(gson.toJson(doa.finndAll()), 200, exchange);
                    break;
                case "POST":
                    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    User user = gson.fromJson(body, User.class);
                    doa.create(user);
                    ResponseUtil.sendResponse(gson.toJson(doa.finndAll()), 201, exchange);
                    break;
                default:
                    ResponseUtil.sendResponse("{\"error\":\"Method not allowed\"}", 405, exchange);
            }
        } catch (SQLException ex) {
            ResponseUtil.sendResponse("{\"error\":\"Database error\"}", 500, exchange);
        }
    }
}