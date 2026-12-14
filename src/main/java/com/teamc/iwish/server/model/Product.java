/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.model;

import java.math.BigDecimal;

/**
 *
 * @author youssefmohamed
 */
public class Product {
    private final Integer id;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final String imageUrl;

    public Product(Integer id, String name, String description,
                   BigDecimal price, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
}