
package com.teamc.iwish.server.router;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Router implements HttpHandler {

    private final Map<String, RequestHandler> routes = new HashMap<>();

    public void addRoute(String method, String path, RequestHandler handler) {
        String key = method + " " + path;
        routes.put(key, handler);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        String key = method + " " + path;

        RequestHandler handler = routes.get(key);

        if (handler != null) {
            handler.handle(exchange);
        } else {
            String response = "{\"error\":\"Route not found\"}";
            byte[] bytes = response.getBytes("UTF-8");

            exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(404, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        }
    }
}
