/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.models;

import java.time.OffsetDateTime;

/**
 *
 * @author youssefmohamed
 */
public class User {
    private Integer id;
    private String fullname;
    private String username;
    private String email;
    private String passwordHash;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    
    public User(
            Integer id,
            String fullname,
            String username,
            String email,
            String passwordHash,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        this.id = id;
        this.fullname = fullname;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    public Integer getId() {
        return this.id;
    }
    
    public String getFullname() {
        return this.fullname;
    }
    
    public String getUsername() {
        return this.username;
    }
    
    public String getEmail() {
        return this.email;
    }
    
    public String getPasswordHash() {
        return this.passwordHash;
    }
    
    public OffsetDateTime getCreatedAt() {
        return this.createdAt;
    }
    
    public OffsetDateTime getUpdatedAt() {
        return this.updatedAt;
    }
}
