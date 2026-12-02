/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.router;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author DAR_MR
 */
public class Router  implements HttpHandler{

    private final Map<String, RequestHandler> routes = new HashMap<>();      //collection of data

    public void addRoute(String method, String path, RequestHandler handler) {

        String key = method + " " + path;

        routes.put(key, handler);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path=exchange.getRequestURI().getPath();
        String key =method+ " "+path;
        RequestHandler handler = routes.get(key);       //search in routes 
        if (handler !=null){ handler.handle(exchange); }
        else{
       
            
        }
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
    
}
