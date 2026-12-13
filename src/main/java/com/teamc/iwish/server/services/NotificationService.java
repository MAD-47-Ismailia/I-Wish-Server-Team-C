/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.services;

import com.teamc.iwish.server.doa.NotificationDOA;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 *
 * @author DAR_MR
 */
public class NotificationService {

    private final NotificationDOA doa = new NotificationDOA();

    // ينادى عليها بعد أي contribution جديدة: لو الهدية اكتملت تبعت للمساهمين ولصاحب الهدية
    public int notifyContributorsIfCompleted(int wishOwnerId, int productId) throws SQLException {
        if (!doa.isItemCompleted(wishOwnerId, productId)) {
            return 0;
        }
        int toContributors = doa.notifyContributors(wishOwnerId, productId);
        int toOwner = doa.notifyOwner(wishOwnerId, productId);
        return toContributors + toOwner;
    }

    public List<Map<String, Object>> getUserNotifications(int userId) throws SQLException {
        return doa.findByUserId(userId);
    }
}
