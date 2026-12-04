/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.services;

import com.teamc.iwish.server.dto.request.SignupRequest;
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
    
    public User signup(
            SignupRequest signupRequest
    ) throws SQLException {
        validateUserSignup(signupRequest);
        
        signupRequest.fullname = signupRequest.fullname.trim();
        signupRequest.username = signupRequest.username.trim();
        signupRequest.email = signupRequest.email.trim();
        
        String hashedPassword = BCrypt.hashpw(signupRequest.password, BCrypt.gensalt(16));
        
        User user = new User(
            null,
            signupRequest.fullname,
            signupRequest.username,
            signupRequest.email,
            hashedPassword,
            null,
            null
            );
        
        return userRepo.createUser(user);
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
    
    private void validateUserSignup(
            SignupRequest signupRequest
        ) throws IllegalArgumentException {
        
        validateFullName(signupRequest.fullname);
        
        validateUsernameNotBlank(signupRequest.username);
        validateUsernameAvailablity(signupRequest.username);
        
        validateEmailNotBlank(signupRequest.email);
        validateEmailAvailablity(signupRequest.email);
        
        validatePasswordNotBlank(signupRequest.password);
    }
    
    private void validateFullName(
            String fullname
    ) {
        if (fullname == null || fullname.isBlank()) {
            throw new IllegalArgumentException("Fullname is required");
        }
    }
    
    private void validateUsernameNotBlank(String username) throws IllegalArgumentException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
    }
    
    private void validateUsernameAvailablity(String username) throws IllegalArgumentException {
        
    }
    
    private void validateEmailNotBlank(String email) throws IllegalArgumentException {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
    }
    
    private void validateEmailAvailablity(String email) throws IllegalArgumentException {
        
    }
    
    private void validatePasswordNotBlank(String password) throws IllegalArgumentException {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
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
