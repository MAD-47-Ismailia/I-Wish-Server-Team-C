/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.doa;

import com.teamc.iwish.server.DBConnection.QRunner;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author youssefmohamed
 */
public class ContributionDOA {
    
    private final QRunner db = new QRunner();

    public Map<String, Object> createContribution(
            int userId,
            int wishOwnerId,
            int productId,
            BigDecimal amount
    ) throws SQLException {

        validateAmount(amount);

        return db.transaction(connection ->
                executeContributionTransaction(
                        connection, userId,
                        wishOwnerId, productId, amount));
}

    private Map<String, Object> executeContributionTransaction(
            Connection connection,
            int userId,
            int wishOwnerId,
            int productId,
            BigDecimal amount
    ) throws SQLException {

        lockWishlistItem(connection, wishOwnerId, productId);
        validateContributorEligibility(connection, userId, wishOwnerId);
        Map<String, Object> item =
                getWishlistItemDetails(connection, wishOwnerId, productId);

        Map<String, Object> result = 
                processContribution(connection, userId, wishOwnerId, productId, amount, item);

        handleCompletion(connection, wishOwnerId, productId, item, result);

        return buildResponse(
                (int) result.get("contributionId"),
                amount,
                (BigDecimal) item.get("product_price"),
                (Map<String, Object>) result.get("progress")
        );
    }

    private void validateContributorEligibility(
            Connection connection, int userId, int wishOwnerId
    ) throws SQLException {
        validateDifferentUsers(userId, wishOwnerId);
        validateContributor(connection, userId);
        validateFriendship(connection, userId, wishOwnerId);
    }

    private Map<String, Object> processContribution(
            Connection connection, int userId,
            int wishOwnerId, int productId,
            BigDecimal amount, Map<String, Object> item
    ) throws SQLException {
        BigDecimal productPrice = (BigDecimal) item.get("product_price");
        BigDecimal totalRaised = (BigDecimal) item.get("total_raised");
        validateContributionAmount(amount, productPrice, totalRaised);
        int contributionId = insertContribution(
                connection, userId,
                wishOwnerId, productId, amount
        );

        Map<String, Object> progress = 
                calculateProgress(productPrice, totalRaised, amount);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("contributionId", contributionId);
        result.put("progress", progress);

        return result;
    }

    private void handleCompletion(
            Connection connection,
            int wishOwnerId,
            int productId,
            Map<String, Object> item,
            Map<String, Object> result
    ) throws SQLException {

        Map<String, Object> progress =
                (Map<String, Object>) result.get("progress");

        boolean completed = (boolean) progress.get("completed");

        if (!completed) {
            return;
        }
        String productName = (String) item.get("product_name");
        notifyOwner(connection, wishOwnerId, productId, productName);
        notifyContributors(connection, wishOwnerId, productId, productName);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Contribution amount must be greater than zero."
            );
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Contribution amount cannot have more than 2 decimal places."
            );
        }
    }

    private void lockWishlistItem(Connection connection, int wishOwnerId, int productId) throws SQLException {

        String sql = "SELECT user_id FROM wishlist WHERE user_id = ? AND product_id = ? FOR UPDATE";

        List<Map<String, Object>> result = db.query(connection, sql, wishOwnerId, productId);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Wishlist item does not exist."
            );
        }
    }

    private void validateDifferentUsers(int userId, int wishOwnerId) {
        if (userId == wishOwnerId) {
            throw new IllegalArgumentException(
                    "You cannot contribute to your own wishlist."
            );
        }
    }

    private void validateContributor(Connection connection, int userId) throws SQLException {
        String sql = "SELECT id FROM users WHERE id = ?";
        List<Map<String, Object>> result = db.query(
                connection,
                sql,
                userId
        );
        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Contributor does not exist."
            );
        }
    }

    private void validateFriendship(Connection connection, int userId, int wishOwnerId)
            throws SQLException {

        String sql = 
            "SELECT 1 FROM friendships "+
            "WHERE status = 'accepted' " +
            "  AND ((sender_id = ? AND receiver_id = ?) " +
            "      OR (sender_id = ? AND receiver_id = ?))";
            

        List<Map<String, Object>> result = db.query(connection, sql, userId,
                wishOwnerId, wishOwnerId, userId);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "You can only contribute to a friend's wishlist."
            );
        }
    }

    private Map<String, Object> getWishlistItemDetails(
            Connection connection,
            int wishOwnerId,
            int productId
    ) throws SQLException {

        String sql = """
            SELECT p.id AS product_id, p.name AS product_name, p.price AS product_price,
                COALESCE(SUM(c.amount), 0) AS total_raised
            FROM wishlist w
            JOIN products p
                ON p.id = w.product_id
            LEFT JOIN contribution c
                ON c.wish_owner_id = w.user_id AND c.product_id = w.product_id
            WHERE w.user_id = ? AND w.product_id = ?
            GROUP BY p.id, p.name, p.price
            """;

        List<Map<String, Object>> result = db.query(connection, sql, wishOwnerId, productId);
        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Wishlist item not found."
            );
        }
        Map<String, Object> item = result.get(0);
        BigDecimal productPrice = (BigDecimal) item.get("product_price");
        if (productPrice == null || productPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "This product does not have a valid price."
            );
        }

        return item;
    }

    private void validateContributionAmount(
            BigDecimal amount,
            BigDecimal productPrice,
            BigDecimal totalRaised
    ) {

        BigDecimal remaining = productPrice.subtract(totalRaised);

        if (remaining.signum() <= 0) {
            throw new IllegalArgumentException(
                    "This wishlist item is already completed."
            );
        }

        if (amount.compareTo(remaining) > 0) {
            throw new IllegalArgumentException(
                    "Contribution exceeds the remaining amount. "
                    + "Remaining: " + remaining
            );
        }
    }

    private int insertContribution(
            Connection connection,
            int userId,
            int wishOwnerId,
            int productId,
            BigDecimal amount
    ) throws SQLException {

        String sql =
            "INSERT INTO contribution (contributer_id, wish_owner_id, product_id, amount) " +
            "VALUES (?, ?, ?, ?) " +
            "RETURNING id";

        List<Map<String, Object>> result = db.query(
                connection, sql,
                userId, wishOwnerId,
                productId, amount);

        if (result.isEmpty()) {
            throw new SQLException(
                    "Failed to create contribution."
            );
        }

        return ((Number) result.get(0).get("id")).intValue();
    }

    private Map<String, Object> calculateProgress(
            BigDecimal productPrice,
            BigDecimal totalRaised,
            BigDecimal amount
    ) {

        BigDecimal newTotal = totalRaised.add(amount);
        BigDecimal remaining = productPrice.subtract(newTotal);
        boolean completed = remaining.signum() == 0;
        BigDecimal percentage = newTotal
                .multiply(BigDecimal.valueOf(100))
                .divide(productPrice, 2, RoundingMode.HALF_UP);

        Map<String, Object> progress = new LinkedHashMap<>();

        progress.put("totalRaised", newTotal);
        progress.put("remainingAmount", remaining);
        progress.put("percentage", percentage);
        progress.put("completed", completed);

        return progress;
    }

    private void notifyOwner(
            Connection connection,
            int wishOwnerId,
            int productId,
            String productName
    ) throws SQLException {

        String sql =
            "INSERT INTO notification (user_id, message, type, product_id) " +
            "VALUES (?, ?, 'OWNER_COMPLETED', ?)";

        String message = "Your friends have completed your wishlist item: "
                + productName + ". Enjoy your gift!";

        db.update(connection, sql, wishOwnerId, message, productId);
    }

    private void notifyContributors(
            Connection connection,
            int wishOwnerId,
            int productId,
            String productName
    ) throws SQLException {

        String sql =
            "INSERT INTO notification ( user_id, contribution_id, message, type, product_id) " +
            "SELECT c.contributer_id, MIN(c.id), ?, 'CONTRIBUTOR_COMPLETED', ? " +
            "FROM contribution c " +
            "WHERE c.wish_owner_id = ? AND c.product_id = ? " +
            "GROUP BY c.contributer_id";
            

        String message = "The gift '" + productName
                + "' is now fully funded. Thank you for contributing!";

        db.update(connection, sql, message, productId, wishOwnerId, productId);
    }

    private Map<String, Object> buildResponse(
            int contributionId,
            BigDecimal amount,
            BigDecimal productPrice,
            Map<String, Object> progress
    ) {

        boolean completed = (boolean) progress.get("completed");
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(
                "message",
                completed
                        ? "Wishlist item completed successfully!"
                        : "Contribution added successfully."
        );

        response.put("contributionId", contributionId);
        response.put("amount", amount);
        response.put("totalRaised", progress.get("totalRaised"));
        response.put("productPrice", productPrice);
        response.put("remainingAmount", progress.get("remainingAmount"));
        response.put("percentage", progress.get("percentage"));
        response.put("completed", completed);

        return response;
    }
}