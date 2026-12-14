/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request.auth;

/**
 *
 * @author youssefmohamed
 */
public class ValidetUsernameUniqueRequest {
    private String username;
    
    public ValidetUsernameUniqueRequest() {
        
    }
    
    public ValidetUsernameUniqueRequest(String username) {
        this.username = username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getUsername() {
        return this.username;
    }
}
