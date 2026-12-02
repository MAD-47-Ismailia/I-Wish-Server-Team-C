/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.router.RequestHandler;
import java.io.IOException;

/**
 *
 * @author DAR_MR
 */
public class UserHandler implements RequestHandler{        //just to check server working or not

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        
       String response = "{\"status\":\"Server is running\"}";
       ResponseUtil.sendResponse(response, 200, exchange);
        
       
    }
    
}
