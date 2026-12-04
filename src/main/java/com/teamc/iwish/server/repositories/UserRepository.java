/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.repositories;

import com.teamc.iwish.server.DBConnection.DatabaseConnection;
import com.teamc.iwish.server.models.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Optional;

/**
 *
 * @author youssefmohamed
 */
public class UserRepository {
    
    public Optional<User> findByEmailOrUsername(
            String identifier
    ) throws SQLException {
        String sql = "SELECT * FROM users " +
                "WHERE LOWER(email) = LOWER(?) " +
                "OR LOWER(username) = LOWER(?)";
        
        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
            ) {
            statement.setString(1, identifier);
            statement.setString(2, identifier);
            try(ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    User user = new User(
                            (Integer)result.getInt("id"),
                            result.getString("fullname"),
                            result.getString("username"),
                            result.getString("email"),
                            result.getString("password_hash"),
                            result.getObject(
                                    "created_at",
                                    OffsetDateTime.class
                            ),
                            result.getObject(
                                    "updated_at",
                                    OffsetDateTime.class
                            )
                    );
                    
                    return Optional.of(user);
                }
            }
        }
        
        throw new SQLException("User not found.");
    }
    
    public User createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (fullname, username, email, password_hash) " +
                "VALUES (?, ?, ?, ?) " +
                "RETURNING id, created_at, updated_at";
        
        try(
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
            ) {
            
            statement.setString(1, user.getFullname());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getPasswordHash());
            
            try (ResultSet result = statement.executeQuery(sql)) {
                if (result.next()) {
                    return new User(
                            result.getInt("id"),
                            user.getFullname(),
                            user.getUsername(),
                            user.getEmail(),
                            user.getPasswordHash(),
                            result.getObject(
                                    "created_at",
                                    OffsetDateTime.class
                            ),
                            result.getObject(
                                    "updated_at",
                                    OffsetDateTime.class
                            )
                    );
                }
            }
        }
        
        throw new SQLException("Failed to create user.");
    }
}
