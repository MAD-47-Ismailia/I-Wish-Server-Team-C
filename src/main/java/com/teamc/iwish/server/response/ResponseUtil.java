/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.response;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;

/**
 *
 * @author DAR_MR
 */
public class ResponseUtil {
    public static void  sendResponse(String response ,int statusCode, HttpExchange exchange ){
        
        try {

            byte[] bytes = response.getBytes();
            exchange.getResponseHeaders().set("content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
            
        } catch (IOException ex) {
            System.getLogger(ResponseUtil.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
