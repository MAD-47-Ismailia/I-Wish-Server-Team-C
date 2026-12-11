/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.model;

import java.time.OffsetDateTime;

/**
 *
 * @author youssefmohamed
 */
public class Conversation {

    private Integer id;
    private String type;
    private String name;
    private Integer createdBy;
    private OffsetDateTime createdAt;

    private Integer wishOwnerId;
    private Integer productId;

    public Conversation(
            Integer id,
            String type,
            String name,
            Integer createdBy,
            OffsetDateTime createdAt,
            Integer wishOwnerId,
            Integer productId
    ) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.wishOwnerId = wishOwnerId;
        this.productId = productId;
    }

    public Integer getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public Integer getWishOwnerId() {
        return wishOwnerId;
    }

    public Integer getProductId() {
        return productId;
    }
}