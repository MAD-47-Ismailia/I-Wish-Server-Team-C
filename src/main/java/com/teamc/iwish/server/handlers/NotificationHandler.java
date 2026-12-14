/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.router.RequestHandler;
import com.teamc.iwish.server.services.NotificationService;

/**
 *
 * @author DAR_MR
 */
public class NotificationHandler implements RequestHandler {

    private final NotificationService service = new NotificationService();

    @Override
    public void handle(HttpExchange exchange) throws Exception {
        if (!exchange.getRequestMethod().equals("GET")) {
            ResponseUtil.sendError(405, "Method not allowed", exchange);
            return;
        }

        String query = exchange.getRequestURI().getQuery();

        if (query == null || !query.startsWith("userId=")) {
            ResponseUtil.sendError(400, "Use ?userId=", exchange);
            return;
        }

        int userId;
        try {
            userId = Integer.parseInt(query.replace("userId=", ""));
        } catch (NumberFormatException ex) {
            ResponseUtil.sendError(400, "userId must be a number", exchange);
            return;
        }

        ResponseUtil.sendJson(service.getUserNotifications(userId), 200, exchange);
    }
}