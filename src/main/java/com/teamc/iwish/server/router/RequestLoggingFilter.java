/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.router;


import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.security.Principal;
import java.util.function.Consumer;

/**
 *
 * @author youssefmohamed
 */
public class RequestLoggingFilter extends Filter {

    private final Consumer<String> logger;

    public RequestLoggingFilter(Consumer<String> logger) {
        this.logger = logger;
    }

    @Override
    public String description() {
        return "Logs incoming HTTP requests";
    }

    @Override
    public void doFilter(
            HttpExchange exchange,
            Chain chain
    ) throws IOException {

        long startTime = System.currentTimeMillis();

        String method = exchange.getRequestMethod();

        String endpoint = exchange.getRequestURI().toString();

        String ipAddress = exchange.getRemoteAddress()
                .getAddress()
                .getHostAddress();

        Principal principal = exchange.getPrincipal();

        String username = principal == null
                ? "Unauthenticated"
                : principal.getName();

        logger.accept("HTTP REQUEST: " + method + " " + endpoint);
        logger.accept("Client: " + username);
        logger.accept("IP Address: " + ipAddress);

        try {

            chain.doFilter(exchange);

        } catch (IOException | RuntimeException ex) {

            logger.accept("Request failed: " + ex.getMessage());

            throw ex;

        } finally {

            long duration =
                    System.currentTimeMillis() - startTime;

            logger.accept(
                    "Request completed in " + duration + " ms"
            );

        }
    }
}