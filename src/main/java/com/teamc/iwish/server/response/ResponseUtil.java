/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.response;


import com.sun.net.httpserver.HttpExchange;
import com.google.gson.Gson;   // for jsin objects handling 
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;

/**
 *
 * @author DAR_MR
 */
public class ResponseUtil {
    private static final Gson gson = new Gson();

    public static void sendResponse(String response, int statusCode, HttpExchange exchange) {
        
        try {

            byte[] bytes = response.getBytes();
            exchange.getResponseHeaders().set("content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, bytes.length); // must added for successful send and recieve for request 
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
            
        } catch (IOException ex) {
            System.getLogger(ResponseUtil.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
    }
    public static void sendJson(Object data, int statusCode, HttpExchange exchange) {
        sendResponse(gson.toJson(data), statusCode, exchange);
    }

    public static void sendError(int statusCode, String message, HttpExchange exchange) {
        sendResponse("{\"error\":\"" + message + "\"}", statusCode, exchange);
    }

    public static <T> T readBody(HttpExchange exchange, Class<T> type) throws IOException {
    String body = new String(exchange.getRequestBody().readAllBytes());
    return gson.fromJson(body, type);
}

}
