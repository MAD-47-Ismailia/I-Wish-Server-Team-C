package com.teamc.iwish.server.DBConnection;

import org.mindrot.jbcrypt.BCrypt;

public class AddLoginUser {
    public static void main(String[] args) throws Exception {
        String hash = BCrypt.hashpw("JIMTalks", BCrypt.gensalt());
        int rows = new QRunner().update(
            "INSERT INTO users (full_name, username, email, password_hash, created_at, updated_at) "
            + "VALUES (?, ?, ?, ?, now(), now())",
            "Login Tester", "LoginT", "LTst@iwish.com", hash);
        System.out.println("Rows inserted: " + rows);
    }
}