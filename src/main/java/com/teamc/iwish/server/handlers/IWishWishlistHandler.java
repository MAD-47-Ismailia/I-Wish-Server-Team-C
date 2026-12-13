/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.handlers;

import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.doa.WishListDOA;
import com.teamc.iwish.server.dto.request.AddToWishlistRequest;
import com.teamc.iwish.server.model.WishList;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.router.RequestHandler;
import java.sql.SQLException;
import java.util.Map;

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
                 if (doa.isInWishlist(item.getUserId(), item.getProductId())) {
                    sendFail(409, "Product is already in the wishlist", exchange);
                    break;
                }
                doa.addPTWLById( item.getUserId(), item.getProductId());
                ResponseUtil.sendJson(doa.finalAll(), 201, exchange);
                break;
              case "DELETE" :
               removeWish(exchange);
                break;
                
        
        default:
         ResponseUtil.sendError(405 ,"Method not allowed" ,exchange);
            
    
    }
    }
    private void addProductToWishlist(HttpExchange exchange) throws Exception {
        AddToWishlistRequest request;
        try {
              request = ResponseUtil.readBody(exchange, AddToWishlistRequest.class);
        } catch (JsonSyntaxException ex) {
            sendFail(400, "Invalid request body", exchange);
            return;
        }
         if (request == null || request.getUserId() == null || request.getProductId() == null) {
             sendFail(400, "userId and productId are required", exchange);
              return;
        }
        int userId = request.getUserId();
        int productId = request.getProductId();
        try {
            if (!doa.userExists(userId)) {
                   sendFail(404, "User not found", exchange);
                  return;
            }
           if (!doa.productExists(productId)) {
                sendFail(404, "Product not found", exchange);
                return;
            }
           if (doa.isInWishlist(userId, productId)) {
                sendFail(409, "Product is already in the wishlist", exchange);
                return;
            }
           
                
            int rows = doa.addPTWLById(userId, productId);
            if (rows == 1) {
                ResponseUtil.sendJson(Map.of(
                         "success", true,
                        "message", "Product added to wishlist successfully",
                        "userId", userId,
                        "productId", productId
                ), 201, exchange);
              } else {
                sendFail(500, "Failed to add product to wishlist", exchange);
            }

         } catch (SQLException ex) {
            sendFail(500, "Database error: " + ex.getMessage(), exchange);
}
    }
     private void sendFail(int statusCode, String message, HttpExchange exchange) {
        ResponseUtil.sendJson(Map.of(
             "success", false,
            "message", message), statusCode, exchange);
    }

         private void removeWish(HttpExchange exchange) throws Exception {
        String query = exchange.getRequestURI().getQuery();
        int userId = param(query, "userId");
        int productId = param(query, "productId");

        if (userId < 0 || productId < 0) {
            sendFail(400, "userId and productId are required", exchange);
            return;
        }
        if (!doa.isInWishlist(userId, productId)) {
            sendFail(404, "Wish not found", exchange);
            return;
        }
        if (doa.raisedFor(userId, productId) > 0) {
            sendFail(409, "Wish has contributions and cannot be removed", exchange);
            return;
        }
        
        doa.removeFromWishlist(userId, productId);
        ResponseUtil.sendJson(Map.of("success", true, "message", "Wish removed"), 200, exchange);
    }

    // returns the number after "name=" in the query, or -1 if missing or not a number
    private int param(String query, String name) {
        if (query == null) return -1;
        for (String part : query.split("&")) {
            String[] pair = part.split("=");
            if (pair.length == 2 && pair[0].equals(name)) {
                try {
                    return Integer.parseInt(pair[1]);
                } catch (NumberFormatException ex) {
                    return -1;
                }
            }
        }
        return -1;
    }
     
}


    

