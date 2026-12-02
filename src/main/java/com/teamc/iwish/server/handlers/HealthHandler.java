
package com.teamc.iwish.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.router.RequestHandler;
import com.teamc.iwish.server.response.ResponseUtil;
import java.io.IOException;

public class HealthHandler implements RequestHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String response = "{\"status\":\"Server is running\"}";

        ResponseUtil.sendResponse(exchange, 200, response);
    }
}
