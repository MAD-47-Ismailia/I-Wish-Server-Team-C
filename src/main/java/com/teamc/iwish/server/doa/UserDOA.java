
package com.teamc.iwish.server.doa;
import com.teamc.iwish.server.DBConnection.QRunner;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import com.teamc.iwish.server.model.User;
import java.util.Optional;

/**
 *
 * @author MGamal
 */
public class UserDOA {
    
   private final QRunner db = new QRunner();
   
   
   public List<Map<String, Object>> findAll() throws SQLException {
        return db.query("""
            SELECT id, full_name, username, email, created_at, updated_at
            FROM users
            """);
    }
   
    public Optional<User> findByEmailOrUsername(String identifier) throws SQLException {
        List<Map<String, Object>> results = db.query("SELECT * FROM users" + 
                " WHERE LOWER(email) = LOWER(?) " +
                " OR LOWER(username) = LOWER(?)"
                , identifier, identifier);
        
        if (results.isEmpty()) return Optional.empty();
        
        Map<String, Object> row = results.get(0);
        
        User user = new User(
                        ((Number) row.get("id")).intValue(),
                        (String) row.get("full_name"),
                        (String) row.get("username"),
                        (String) row.get("email"),
                        (String) row.get("password_hash"),
                        null,
                        null
                );
        return Optional.of(user);
    }
    
    public boolean existsByUsername(String username)
            throws SQLException {

        String sql = """
            SELECT id FROM users
            WHERE LOWER(username) = LOWER(?)
            """;

        return !db.query(sql, username).isEmpty();
    }
    
    public boolean existsByEmail(String email)
            throws SQLException {

        String sql = """
            SELECT id FROM users
            WHERE LOWER(email) = LOWER(?)
            """;

        return !db.query(sql, email).isEmpty();
    }
    
    public User create(User user) throws SQLException {

        String sql = """
            INSERT INTO users
            (full_name, username, email, password_hash)
            VALUES (?, ?, ?, ?)
            RETURNING id, created_at, updated_at
            """;

        List<Map<String, Object>> results = db.query(
                sql,
                user.getFullname(),
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash()
        );

        if (results.isEmpty()) {
            throw new SQLException("Failed to create user.");
        }

        Map<String, Object> row = results.get(0);

        return new User(
                ((Number) row.get("id")).intValue(),
                user.getFullname(),
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash(),
                null,
                null
        );
    }

}
