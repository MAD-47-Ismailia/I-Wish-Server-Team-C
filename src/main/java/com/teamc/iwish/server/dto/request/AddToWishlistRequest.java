/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request;

/**
 *
 * @author DAR_MR
 */
public class AddToWishlistRequest {
    private Integer userId;
    private Integer productId;

    public Integer getUserId() {
        return userId;
    }

    public Integer getProductId() {
        return productId;
    }
}
