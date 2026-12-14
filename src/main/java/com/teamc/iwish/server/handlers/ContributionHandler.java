/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.dto.request.ContributionRequest;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.router.RequestHandler;
import com.teamc.iwish.server.services.ContributionService;
import java.sql.SQLException;

/**
 *
 * @author youssefmohamed
 */
public class ContributionHandler implements RequestHandler {

    private final ContributionService service =
            new ContributionService();

    @Override
    public void handle(HttpExchange exchange) throws Exception {

        if (!exchange.getRequestMethod().equals("POST")) {
            ResponseUtil.sendError(405, "Method not allowed.", exchange);
            return;
        }

        try {
            ContributionRequest request =
                    ResponseUtil.readBody(exchange, ContributionRequest.class);

            var result = service.contribute(request);
            ResponseUtil.sendJson(result, 201, exchange);
        } catch (IllegalArgumentException ex) {
            ResponseUtil.sendError(400, ex.getMessage(), exchange);
        } catch (JsonParseException ex) {
            ResponseUtil.sendError(400, "Invalid JSON request body.", exchange);
        } catch (SQLException ex) {
            ex.printStackTrace();
            ResponseUtil.sendError(500, "Failed to process contribution.", exchange);
        }
    }
}