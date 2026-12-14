package com.teamc.iwish.server.doa;

import com.teamc.iwish.server.DBConnection.QRunner;
import com.teamc.iwish.server.model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProductDOA {

    private final QRunner db = new QRunner();

    public List<Map<String, Object>> findAll() throws SQLException {
        return db.query("SELECT * FROM products");
    }
    public List<Product> findProducts() throws SQLException {
        List<Map<String, Object>> rows = db.query(
                "SELECT id, name, description, price, image_url "
              + "FROM products ORDER BY id");

        List<Product> products = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            products.add(toProduct(row));
        }
        return products;
    }
    
    public Product insert(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, description, price, image_url) "
                   + "VALUES (?, ?, ?, ?) RETURNING id";

        List<Map<String, Object>> rows = db.query(
                sql,
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getImageUrl()
        );

        int newId = ((Number) rows.get(0).get("id")).intValue();

        return new Product(
                newId,
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getImageUrl()
        );
    }

    private Product toProduct(Map<String, Object> row) {
        Object price = row.get("price");

        return new Product(
                ((Number) row.get("id")).intValue(),
                (String) row.get("name"),
                (String) row.get("description"),
                price == null ? null : new BigDecimal(price.toString()),
                (String) row.get("image_url")
        );
    }
}