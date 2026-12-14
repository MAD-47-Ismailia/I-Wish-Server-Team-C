/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request.auth;

/**
 *
 * @author youssefmohamed
 */
public class ValidetEmailUniqueRequest {
    private String email;
    
    public ValidetEmailUniqueRequest() {
        
    }
    
    public ValidetEmailUniqueRequest(String email) {
        this.email = email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getEmail() {
        return this.email;
    }
}
