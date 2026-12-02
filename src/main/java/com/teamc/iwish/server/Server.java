
package com.teamc.iwish.server;

import com.sun.net.httpserver.HttpServer;
import com.teamc.iwish.server.router.Router;
import com.teamc.iwish.server.handlers.HealthHandler;
import java.io.IOException;
import java.net.InetSocketAddress;

public class Server {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {

        Router router = new Router();

        router.addRoute("GET", "/health", new HealthHandler());

        HttpServer server = HttpServer.create(
            new InetSocketAddress(PORT), 0
        );

        server.createContext("/", router);

        server.start();

        System.out.println("Server running on port " + PORT);
    }
}
