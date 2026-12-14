/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request.chat;

/**
 *
 * @author youssefmohamed
 */
public class JoinSecretChatRequest {

    private Integer wishOwnerId;
    private Integer productId;
    private Integer userId;

    public Integer getWishOwnerId() {
        return wishOwnerId;
    }

    public Integer getProductId() {
        return productId;
    }

    public Integer getUserId() {
        return userId;
    }
}