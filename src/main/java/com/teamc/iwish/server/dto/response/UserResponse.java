/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.response;

/**
 *
 * @author youssefmohamed
 */
public class UserResponse {
    public Integer id;
    public String fullname;
    public String username;
    public String email;

    public UserResponse(
            Integer id,
            String fullname,
            String username,
            String email
    ) {
        this.id = id;
        this.fullname = fullname;
        this.username = username;
        this.email = email;
    }
    public UserResponse() {
        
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
}
