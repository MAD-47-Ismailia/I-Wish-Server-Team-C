/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request.auth;

/**
 *
 * @author youssefmohamed
 */
public class SignupRequest {
    public String fullname;
    public String username;
    public String email;
    public String password;
    
    public SignupRequest(String fullname, String username, String email, String password) {
        this.fullname = fullname;
        this.username = username;
        this.email = email;
        this.password = password;
    }
    
    public SignupRequest() {
        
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
    
    public String getPassword() {
        return this.password;
    }
}
