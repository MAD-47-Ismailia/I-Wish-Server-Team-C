
package com.teamc.iwish.server.doa;
import com.teamc.iwish.server.DBConnection.QRunner;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import com.teamc.iwish.server.model.User;

/**
 *
 * @author MGamal
 */
public class UserDOA {
    
   private final QRunner db = new QRunner();
   
   
   public List<Map<String,Object>> finndAll() throws SQLException {
       
       return db.query("select * from users");
       
   }
  public int create(User user) throws SQLException {
    return db.update("INSERT INTO users (full_name, username, email) VALUES (?, ?, ?)",
            user.getFullName(), user.getUsername(), user.getEmail());
}
       
   
   
           
    
    
    
}
