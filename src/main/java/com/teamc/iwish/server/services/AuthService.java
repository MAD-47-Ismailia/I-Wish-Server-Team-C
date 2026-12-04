/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.services;

import com.teamc.iwish.server.models.User;
import com.teamc.iwish.server.repositories.UserRepository;
import java.sql.SQLException;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author youssefmohamed
 */
public class AuthService {
    private final UserRepository userRepo;
    
    public AuthService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }
    
    public User login(
            String identifier,
            String password
    ) throws SQLException {
        
        checkLoginNotBlank(identifier, password);
        
        Optional<User> user = userRepo.findByEmailOrUsername(identifier);
        
        checkUserIntegrity(user, password);
        
        return user.get();
    }
    
    private void checkLoginNotBlank(String identifier, String password) throws IllegalArgumentException {
        if (identifier == null || identifier.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Email/username and password are required."
            ); 
        }
    }
    
    private void checkUserIntegrity(Optional<User> user, String password) throws IllegalArgumentException {
        
        if(user.isEmpty()) {
            throw new IllegalArgumentException("User not found.");
        }
        
        boolean passwordMatches = BCrypt.checkpw(password, user.get().getPasswordHash());
        
        if (!passwordMatches){
            throw new IllegalArgumentException("Invalid credentials.");
        }
        
    }
}
