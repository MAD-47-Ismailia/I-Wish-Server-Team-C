package com.teamc.iwish.server.doa;

import com.teamc.iwish.server.DBConnection.QRunner;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ProductDOA {

    private final QRunner db = new QRunner();

    public List<Map<String, Object>> findAll() throws SQLException {
        return db.query("SELECT * FROM products");
    }
}