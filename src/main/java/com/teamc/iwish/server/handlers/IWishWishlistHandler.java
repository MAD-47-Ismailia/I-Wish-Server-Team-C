/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.doa.WishListDOA;
import com.teamc.iwish.server.models.WishList;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.router.RequestHandler;

/**
 *
 * @author compumart stores
 */
public class IWishWishlistHandler implements RequestHandler {
    
    private final WishListDOA doa = new WishListDOA() ;
    
    public void handle (HttpExchange exchange) throws Exception {
    
        switch(exchange.getRequestMethod()){
            
            case "GET" :
             String query = exchange.getRequestURI().getQuery();

            if (query == null) {
                ResponseUtil.sendJson(doa.finalAll(), 200, exchange);
            } else if (query.startsWith("userId=")) {
                int userId = Integer.parseInt(query.replace("userId=", ""));
                ResponseUtil.sendJson(doa.findWLBYId(userId), 200, exchange);
            } else if (query.startsWith("username=")) {
                String username = query.replace("username=", "");
                ResponseUtil.sendJson(doa.findWLByUn(username), 200, exchange);
            } else {
                ResponseUtil.sendError(400, "Use userId or username", exchange);
            }
            break;
            case "POST" :
                WishList item = ResponseUtil.readBody(exchange, WishList.class);
                doa.addPTWLById( item.getUserId(), item.getProductId());
                ResponseUtil.sendJson(doa.finalAll(), 201, exchange);
                break;
                
        
        default:
        ResponseUtil.sendError(405 ,"Method not allowed" ,exchange);
            
    
    }
    }
}
    

