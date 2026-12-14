/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request;

import java.math.BigDecimal;

/**
 *
 * @author youssefmohamed
 */
public class ContributionRequest {

    private int userId;
    private int wishOwnerId;
    private int productId;
    private BigDecimal amount;

    public int getUserId() {
        return userId;
    }

    public int getWishOwnerId() {
        return wishOwnerId;
    }

    public int getProductId() {
        return productId;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}