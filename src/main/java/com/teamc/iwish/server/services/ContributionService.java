/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.services;

import com.teamc.iwish.server.doa.ContributionDOA;
import com.teamc.iwish.server.dto.request.ContributionRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.Map;

/**
 *
 * @author youssefmohamed
 */
public class ContributionService {

    private final ContributionDOA doa = new ContributionDOA();

    public Map<String, Object> contribute(
            ContributionRequest request
    ) throws SQLException {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request body is required."
            );
        }

        if (request.getUserId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        if (request.getWishOwnerId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid wishlist owner ID."
            );
        }

        if (request.getProductId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID."
            );
        }

        BigDecimal amount = request.getAmount();

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Contribution amount must be greater than zero."
            );
        }

        try {
            amount = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "Contribution amount cannot have more than two decimal places."
            );
        }

        return doa.createContribution(
                request.getUserId(),
                request.getWishOwnerId(),
                request.getProductId(),
                amount
        );
    }
}